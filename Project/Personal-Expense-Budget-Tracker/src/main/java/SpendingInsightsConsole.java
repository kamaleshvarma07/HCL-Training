import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

import com.hcltraining.model.Transaction;
import com.hcltraining.service.SpendingInsights;
import com.hcltraining.service.SpendingInsights.MonthlyTotals;

final class SpendingInsightsConsole {
    private static final int BAR_WIDTH = 20;

    private SpendingInsightsConsole() { }

    static void show(List<Transaction> ledger) {
        Map<YearMonth, MonthlyTotals> months = SpendingInsights.monthlyTotals(ledger);
        if (months.isEmpty()) {
            System.out.println("No transactions to report.");
            return;
        }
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
            showCategories(ledger, entry.getKey(), entry.getValue().expenses());
        }
    }

    private static void showCategories(List<Transaction> ledger, YearMonth month, BigDecimal total) {
        System.out.println("Category split for " + month);
        if (total.signum() == 0) {
            System.out.println("  No expenses.");
            return;
        }
        SpendingInsights.categoryTotals(ledger, month).forEach((category, amount) -> {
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
