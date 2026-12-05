import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletionException;
import java.util.concurrent.Executors;

import com.hcltraining.model.Transaction;
import com.hcltraining.service.SpendingInsights;
import com.hcltraining.service.SpendingInsights.MonthlyReport;
import com.hcltraining.service.SpendingInsights.MonthlyTotals;

final class SpendingInsightsConsole {
    private static final int BAR_WIDTH = 20;

    private SpendingInsightsConsole() { }

    static void show(List<Transaction> ledger) {
        if (ledger.isEmpty()) {
            System.out.println("No transactions to report.");
            return;
        }
        MonthlyReport report;
        try (var workers = Executors.newFixedThreadPool(2)) {
            report = SpendingInsights.monthlyReportAsync(ledger, workers).join();
        } catch (CompletionException failure) {
            var cause = failure.getCause() == null ? failure : failure.getCause();
            if (cause instanceof Error error) {
                throw error;
            }
            System.err.println("Unable to generate spending insights (" + cause.getClass().getSimpleName() + ").");
            return;
        }
        showReport(report);
    }

    private static void showReport(MonthlyReport report) {
        Map<YearMonth, MonthlyTotals> months = report.monthlyTotals();
        BigDecimal peak = months.values().stream()
                .collect(java.util.stream.Collectors.reducing(BigDecimal.ZERO,
                        MonthlyTotals::expenses, BigDecimal::max));
        System.out.println("Monthly trend (bars show expenses relative to the highest month)");
        for (var entry : months.entrySet()) {
            MonthlyTotals month = entry.getValue();
            System.out.printf("%s income=%s expenses=%s %s%n", entry.getKey(),
                    month.income().toPlainString(), month.expenses().toPlainString(),
                    bar(month.expenses(), peak));
        }
        for (var entry : months.entrySet()) {
            Map<String, BigDecimal> categories = report.categoryTotalsByMonth()
                    .getOrDefault(entry.getKey(), Map.of());
            showCategories(entry.getKey(), entry.getValue().expenses(), categories);
        }
    }

    private static void showCategories(YearMonth month, BigDecimal total, Map<String, BigDecimal> categories) {
        System.out.println("Category split for " + month);
        if (total.signum() == 0) {
            System.out.println("  No expenses.");
            return;
        }
        categories.forEach((category, amount) -> {
            BigDecimal percent = amount.movePointRight(2).divide(total, 2, RoundingMode.HALF_UP);
            System.out.printf("  %s %s (%s%%) %s%n", category, amount.toPlainString(),
                    percent.toPlainString(), bar(amount, total));
        });
    }

    private static String bar(BigDecimal amount, BigDecimal scale) {
        int width = scale.signum() == 0 ? 0 : amount.multiply(BigDecimal.valueOf(BAR_WIDTH))
                .divide(scale, 0, RoundingMode.HALF_UP).intValueExact();
        return "#".repeat(width);
    }
}
