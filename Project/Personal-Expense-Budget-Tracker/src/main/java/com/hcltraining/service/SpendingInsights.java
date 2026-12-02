package com.hcltraining.service;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

import com.hcltraining.model.Category;
import com.hcltraining.model.Transaction;

public final class SpendingInsights {
    public record MonthlyTotals(BigDecimal income, BigDecimal expenses) {
        private static MonthlyTotals of(Map<Boolean, BigDecimal> byType) {
            return new MonthlyTotals(byType.get(false), byType.get(true));
        }
    }

    private SpendingInsights() { }

    public static Map<YearMonth, MonthlyTotals> monthlyTotals(List<Transaction> ledger) {
        Map<YearMonth, MonthlyTotals> totals = ledger.stream().collect(Collectors.groupingBy(
                transaction -> YearMonth.from(transaction.getDate()), TreeMap::new,
                Collectors.collectingAndThen(Collectors.partitioningBy(SpendingInsights::isExpense,
                        Collectors.reducing(BigDecimal.ZERO, Transaction::getAmount, BigDecimal::add)),
                        MonthlyTotals::of)));
        return Collections.unmodifiableMap(totals);
    }

    public static Map<String, BigDecimal> categoryTotals(List<Transaction> ledger, YearMonth month) {
        Map<String, BigDecimal> totals = ledger.stream()
                .filter(SpendingInsights::isExpense)
                .filter(transaction -> YearMonth.from(transaction.getDate()).equals(month))
                .collect(Collectors.groupingBy(transaction -> new Category(transaction.getCategory()).key(),
                        TreeMap::new, Collectors.reducing(BigDecimal.ZERO,
                                Transaction::getAmount, BigDecimal::add)));
        return Collections.unmodifiableMap(totals);
    }

    private static boolean isExpense(Transaction transaction) {
        return "EXPENSE".equalsIgnoreCase(transaction.getType().trim());
    }
}
