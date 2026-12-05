import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletionException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import com.hcltraining.model.Transaction;
import com.hcltraining.service.SpendingInsights;

public final class AsyncSpendingInsightsHarness {
    public static void main(String[] args) {
        verifySharedSnapshotAndExactResults();
        verifyJobsOverlap();
        verifyEmptyReport();
        verifyFailedCategoryReport();
    }

    private static void verifySharedSnapshotAndExactResults() {
        List<Transaction> original = List.of(
                transaction(1, "EXPENSE", "Transit", "7.66", "2026-02-02"),
                transaction(2, "INCOME", "Salary", "80.10", "2026-01-31"),
                transaction(3, "EXPENSE", " Food ", "12.34", "2026-02-01"),
                transaction(4, "expense", "FOOD", "0.01", "2026-02-28"),
                transaction(5, "INCOME", "Salary", "30.09", "2026-03-01"));
        var ledger = new ArrayList<>(original);
        var work = new ArrayDeque<Runnable>();
        var pending = SpendingInsights.monthlyReportAsync(ledger, work::addLast);
        check(work.size() == 2 && !pending.isDone(), "both calculations submitted independently");

        ledger.set(0, transaction(6, "EXPENSE", "Other", "123.45", "2026-04-01"));
        work.removeFirst().run();
        check(!pending.isDone(), "one calculation cannot publish a partial report");
        ledger.clear();
        work.removeFirst().run();

        var report = pending.join();
        var expected = SpendingInsights.monthlyTotals(original);
        check(report.monthlyTotals().equals(expected), "exact synchronous monthly totals");
        check(List.copyOf(report.monthlyTotals().keySet()).equals(List.copyOf(expected.keySet())),
                "chronological month order");
        for (var month : expected.keySet()) {
            var actualCategories = report.categoryTotalsByMonth().getOrDefault(month, Map.of());
            var expectedCategories = SpendingInsights.categoryTotals(original, month);
            check(actualCategories.equals(expectedCategories), "exact synchronous categories for " + month);
            check(List.copyOf(actualCategories.keySet()).equals(List.copyOf(expectedCategories.keySet())),
                    "sorted category order for " + month);
        }
        var february = YearMonth.of(2026, 2);
        check(report.monthlyTotals().get(february).expenses().equals(new BigDecimal("20.01")),
                "exact expense total");
        check(report.categoryTotalsByMonth().get(february).get("food").equals(new BigDecimal("12.35")),
                "normalized category and exact cents");
        System.out.println("PASS: independent tasks, one ledger snapshot, both results required, "
                + "and exact synchronous parity for months, categories, and income-only months");
    }

    private static void verifyJobsOverlap() {
        var started = new CountDownLatch(2);
        var ledger = List.<Transaction>of(new Transaction(1, 1, "EXPENSE", "Food", BigDecimal.ONE,
                LocalDate.of(2026, 2, 1), "Test") {
            @Override public String getType() {
                started.countDown();
                try {
                    check(started.await(5, TimeUnit.SECONDS), "both calculations entered the ledger concurrently");
                } catch (InterruptedException failure) {
                    Thread.currentThread().interrupt();
                    throw new AssertionError("parallel check interrupted", failure);
                }
                return super.getType();
            }
        });
        try (var workers = Executors.newFixedThreadPool(2)) {
            var report = SpendingInsights.monthlyReportAsync(ledger, workers).join();
            var february = YearMonth.of(2026, 2);
            check(report.monthlyTotals().get(february).expenses().equals(BigDecimal.ONE), "monthly amount");
            check(report.categoryTotalsByMonth().get(february).get("food").equals(BigDecimal.ONE),
                    "category amount");
        }
        System.out.println("PASS: monthly and category calculations overlap on two worker threads");
    }

    private static void verifyEmptyReport() {
        try (var workers = Executors.newFixedThreadPool(2)) {
            var report = SpendingInsights.monthlyReportAsync(List.of(), workers).join();
            check(report.monthlyTotals().isEmpty() && report.categoryTotalsByMonth().isEmpty(), "empty ledger");
        }
        System.out.println("PASS: empty ledger with a real executor");
    }

    private static void verifyFailedCategoryReport() {
        var injected = new IllegalStateException("Injected category calculation failure");
        var ledger = List.<Transaction>of(new Transaction(1, 1, "EXPENSE", "Food", BigDecimal.ONE,
                LocalDate.of(2026, 2, 1), "Test") {
            @Override public String getCategory() {
                throw injected;
            }
        });
        check(!SpendingInsights.monthlyTotals(ledger).isEmpty(), "monthly totals independently succeed");
        try (var workers = Executors.newFixedThreadPool(2)) {
            try {
                SpendingInsights.monthlyReportAsync(ledger, workers).join();
                throw new AssertionError("expected report failure");
            } catch (CompletionException failure) {
                check(failure.getCause() == injected, "async failure retains the original cause");
            }
        }
        checkConsoleFailure(ledger);
        System.out.println("PASS: category failure retains the cause and console reports it without partial charts");
    }

    private static void checkConsoleFailure(List<Transaction> ledger) {
        var normalOut = System.out;
        var normalErr = System.err;
        var output = new ByteArrayOutputStream();
        var errors = new ByteArrayOutputStream();
        try (var out = new PrintStream(output, true, StandardCharsets.UTF_8);
             var err = new PrintStream(errors, true, StandardCharsets.UTF_8)) {
            System.setOut(out);
            System.setErr(err);
            SpendingInsightsConsole.show(ledger);
        } finally {
            System.setOut(normalOut);
            System.setErr(normalErr);
        }
        check(output.size() == 0, "no partial report appeared on stdout");
        check(errors.toString(StandardCharsets.UTF_8).contains(
                "Unable to generate spending insights (IllegalStateException)."), "console reports the failure");
    }

    private static Transaction transaction(int id, String type, String category, String amount, String date) {
        return new Transaction(id, 1, type, category, new BigDecimal(amount), LocalDate.parse(date), "Test");
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
