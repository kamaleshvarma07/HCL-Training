package com.hcltraining.service;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import com.hcltraining.model.Category;
import com.hcltraining.model.Transaction;
import com.hcltraining.repository.CrudRepository;
import com.hcltraining.repository.InMemoryRepository;

public final class SpendingInsights {
    public record MonthlyTotals(BigDecimal income, BigDecimal expenses) {
        private MonthlyTotals plus(Transaction transaction) {
            return isExpense(transaction)
                    ? new MonthlyTotals(income, expenses.add(transaction.getAmount()))
                    : new MonthlyTotals(income.add(transaction.getAmount()), expenses);
        }
    }

    private static final MonthlyTotals ZERO = new MonthlyTotals(BigDecimal.ZERO, BigDecimal.ZERO);

    private SpendingInsights() { }

    public static Map<YearMonth, MonthlyTotals> monthlyTotals(List<Transaction> ledger) {
        Map<YearMonth, MonthlyTotals> totals = new TreeMap<>();
        for (Transaction transaction : ledger) {
            YearMonth month = YearMonth.from(transaction.getDate());
            totals.put(month, totals.getOrDefault(month, ZERO).plus(transaction));
        }
        return Collections.unmodifiableMap(totals);
    }

    public static Map<String, BigDecimal> categoryTotals(List<Transaction> ledger, YearMonth month) {
        CrudRepository<Category, String> categories = new InMemoryRepository<>(Category::key);
        Map<String, BigDecimal> totals = new TreeMap<>();
        for (Transaction transaction : ledger) {
            if (isExpense(transaction) && YearMonth.from(transaction.getDate()).equals(month)) {
                Category category = new Category(transaction.getCategory());
                if (categories.findById(category.key()).isEmpty()) {
                    categories.save(category);
                }
                totals.merge(category.key(), transaction.getAmount(), BigDecimal::add);
            }
        }
        return Collections.unmodifiableMap(totals);
    }

    private static boolean isExpense(Transaction transaction) {
        return "EXPENSE".equalsIgnoreCase(transaction.getType().trim());
    }
}
