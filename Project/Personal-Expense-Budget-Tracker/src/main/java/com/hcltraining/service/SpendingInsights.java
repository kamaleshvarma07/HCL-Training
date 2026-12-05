package com.hcltraining.service;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.stream.Collector;
import java.util.stream.Collectors;

import com.hcltraining.model.Category;
import com.hcltraining.model.Transaction;

public final class SpendingInsights {
    public record MonthlyTotals(BigDecimal income, BigDecimal expenses) {
        private static MonthlyTotals of(Map<Boolean, BigDecimal> byType) {
            return new MonthlyTotals(byType.get(false), byType.get(true));
        }
    }

    public record MonthlyReport(Map<YearMonth, MonthlyTotals> monthlyTotals,
                                Map<YearMonth, Map<String, BigDecimal>> categoryTotalsByMonth) { }

    private SpendingInsights() { }

    /** Capture the ledger before submitting either read-only calculation. */
    public static CompletableFuture<MonthlyReport> monthlyReportAsync(
            List<Transaction> ledger, Executor executor) {
        List<Transaction> snapshot = List.copyOf(ledger);
        var totals = CompletableFuture.supplyAsync(() -> monthlyTotals(snapshot), executor);
        var categories = CompletableFuture.supplyAsync(() -> categoryTotalsByMonth(snapshot), executor);
        return CompletableFuture.allOf(totals, categories)
                .thenApply(completed -> new MonthlyReport(totals.join(), categories.join()));
    }

    public static Map<YearMonth, MonthlyTotals> monthlyTotals(List<Transaction> ledger) {
        Map<YearMonth, MonthlyTotals> totals = ledger.stream().collect(Collectors.groupingBy(
                SpendingInsights::monthOf, TreeMap::new,
                Collectors.collectingAndThen(Collectors.partitioningBy(SpendingInsights::isExpense,
                        Collectors.reducing(BigDecimal.ZERO, Transaction::getAmount, BigDecimal::add)),
                        MonthlyTotals::of)));
        return Collections.unmodifiableMap(totals);
    }

    public static Map<String, BigDecimal> categoryTotals(List<Transaction> ledger, YearMonth month) {
        Map<String, BigDecimal> totals = ledger.stream()
                .filter(SpendingInsights::isExpense)
                .filter(transaction -> monthOf(transaction).equals(month))
                .collect(sumByCategory());
        return Collections.unmodifiableMap(totals);
    }

    private static Map<YearMonth, Map<String, BigDecimal>> categoryTotalsByMonth(List<Transaction> ledger) {
        Map<YearMonth, Map<String, BigDecimal>> totals = ledger.stream()
                .filter(SpendingInsights::isExpense)
                .collect(Collectors.groupingBy(SpendingInsights::monthOf, TreeMap::new,
                        Collectors.collectingAndThen(sumByCategory(), Collections::unmodifiableMap)));
        return Collections.unmodifiableMap(totals);
    }

    private static Collector<Transaction, ?, TreeMap<String, BigDecimal>> sumByCategory() {
        return Collectors.groupingBy(transaction -> new Category(transaction.getCategory()).key(),
                TreeMap::new, Collectors.reducing(BigDecimal.ZERO, Transaction::getAmount, BigDecimal::add));
    }

    private static YearMonth monthOf(Transaction transaction) {
        return YearMonth.from(transaction.getDate());
    }

    private static boolean isExpense(Transaction transaction) {
        return "EXPENSE".equalsIgnoreCase(transaction.getType().trim());
    }
}
