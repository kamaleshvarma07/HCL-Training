import com.hcltraining.model.Transaction;
import com.hcltraining.service.SpendingInsights;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

class PebtStreamCheck {
    public static void main(String[] args) {
        var month = YearMonth.of(2026, 2);
        var february = List.of(
                transaction(1, "EXPENSE", "groceries", "0.10", "2026-02-01"),
                transaction(2, "EXPENSE", "groceries", "0.20", "2026-02-28"),
                transaction(3, "INCOME", "groceries", "200.00", "2026-02-03"));
        var ledger = List.of(february.get(0), february.get(1), february.get(2),
                transaction(4, "EXPENSE", "groceries", "9.00", "2026-03-01"),
                transaction(5, "EXPENSE", " Groceries ", "1.00", "2026-02-04"));

        var draftDouble = february.stream().filter(PebtStreamCheck::expense)
                .collect(Collectors.groupingBy(Transaction::getCategory,
                        Collectors.summingDouble(t -> t.getAmount().doubleValue())));
        var draftValue = draftDouble.get("groceries");
        if (draftValue != 0.30000000000000004) {
            throw new AssertionError("P1 expected binary rounding reproduction, got " + draftValue);
        }
        System.out.println("REJECT P1 binary rounding " + draftValue);
        expect("P1 exact decimal", Map.of("groceries", new BigDecimal("0.30")),
                SpendingInsights.categoryTotals(february, month));

        try {
            ledger.stream().filter(PebtStreamCheck::expense)
                    .filter(t -> YearMonth.from(t.getDate()).equals(month))
                    .collect(Collectors.toMap(Transaction::getCategory, Transaction::getAmount));
            throw new AssertionError("P2 should reject a duplicate key");
        } catch (IllegalStateException expected) {
            System.out.println("REJECT P2 duplicate-key failure " + expected.getMessage());
        }
        expect("P2 duplicate and canonical categories, month boundaries, and income exclusion",
                Map.of("groceries", new BigDecimal("1.30")), SpendingInsights.categoryTotals(ledger, month));
    }

    private static Transaction transaction(int id, String type, String category, String amount, String date) {
        return new Transaction(id, 1, type, category, new BigDecimal(amount), LocalDate.parse(date), "");
    }

    private static boolean expense(Transaction transaction) {
        return "EXPENSE".equals(transaction.getType());
    }

    private static void expect(String label, Object expected, Object actual) {
        if (!expected.equals(actual)) {
            throw new AssertionError(label + " expected " + expected + ", got " + actual);
        }
        System.out.println("PASS " + label + " " + actual);
    }
}
