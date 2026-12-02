import java.io.IOException;
import java.io.StringReader;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

import com.hcltraining.service.FinanceService;
import com.hcltraining.service.SpendingInsights;

public final class ImportInsightsHarness {
    private static final String HEADER = "accountId,type,category,amount,date,description\n";
    private static final String INCOME = "1,INCOME,Salary,80.10,2026-01-31,Pay\n";

    public static void main(String[] args) throws Exception {
        FinanceService finance = new FinanceService();
        var account = finance.createAccount("Demo", "Cash", new BigDecimal("100.00"));
        check(SpendingInsights.monthlyTotals(finance.getTransactions()).isEmpty(), "empty trend");
        check(finance.getMonthlyCategoryTotals(YearMonth.of(2026, 1)).isEmpty(), "empty categories");
        for (String invalid : new String[]{
                "1,EXPENSE,Food,-1,2026-02-01,Bad amount",
                "1,EXPENSE,Food,abc,2026-02-01,Bad amount syntax",
                "1,EXPENSE,Food,1,2026-02-30,Bad date",
                "2,EXPENSE,Food,1,2026-02-01,Bad account",
                "1,TRANSFER,Food,1,2026-02-01,Bad type",
                "1,EXPENSE,Food,1,2026-02-01,\"unclosed",
                "1,EXPENSE,Food,181,2026-02-01,Insufficient funds"}) {
            reject(finance, HEADER + INCOME + invalid, "Row 3");
            check(finance.getTransactions().isEmpty(), "rejection preserves ledger");
            money(account.getBalance(), "100.00");
        }
        reject(finance, "wrong header", "Row 1");
        var imported = finance.importTransactions(new StringReader(HEADER + INCOME
                + "1,EXPENSE,Food,12.34,2026-02-01,\"Lunch, \"\"special\"\"\"\n"
                + "1,EXPENSE,Transit,7.66,2026-02-02,Ticket\n"));
        check(imported.size() == 3 && imported.getFirst().getId() == 1
                && imported.getLast().getId() == 3, "successful IDs do not skip rejected rows");
        check(imported.get(1).getDescription().equals("Lunch, \"special\""), "quotes and commas");
        money(account.getBalance(), "160.10");
        var totals = SpendingInsights.monthlyTotals(finance.getTransactions());
        check(totals.size() == 2, "two months");
        money(totals.get(YearMonth.of(2026, 1)).income(), "80.10");
        money(totals.get(YearMonth.of(2026, 1)).expenses(), "0");
        money(totals.get(YearMonth.of(2026, 2)).income(), "0");
        money(totals.get(YearMonth.of(2026, 2)).expenses(), "20.00");
        var categories = finance.getMonthlyCategoryTotals(YearMonth.of(2026, 2));
        check(categories.size() == 2, "two expense categories");
        money(categories.get("food"), "12.34");
        money(categories.get("transit"), "7.66");
        checkMultipleRecurringRules(finance, account.getId());
        System.out.println("PASS: atomic FR7 import, BigDecimal FR8 reports, and multiple recurring rule IDs");
    }

    private static void checkMultipleRecurringRules(FinanceService finance, int accountId)
            throws Exception {
        LocalDate start = LocalDate.of(2028, 2, 1);
        var first = finance.addRecurringRule(accountId, "EXPENSE", "Food",
                BigDecimal.ONE, 31, start, "First");
        var second = finance.addRecurringRule(accountId, "EXPENSE", "Transit",
                BigDecimal.ONE, 31, start, "Second");
        check(first.getId() != second.getId() && finance.getRecurringRules().size() == 2, "unique rules");
        var applied = finance.applyRecurringTransactions(LocalDate.of(2028, 2, 29));
        check(applied.size() == 2 && applied.getFirst().getDate().getDayOfMonth() == 29,
                "both rules applied for leap-year month end");
        check(finance.applyRecurringTransactions(LocalDate.of(2028, 2, 29)).isEmpty(), "no repeats");
    }

    private static void reject(FinanceService finance, String input, String expected) throws Exception {
        try {
            finance.importTransactions(new StringReader(input));
            throw new AssertionError("CSV should fail");
        } catch (IOException failure) {
            check(failure.getMessage().contains(expected), failure.getMessage());
        }
    }

    private static void money(BigDecimal actual, String expected) {
        check(actual.compareTo(new BigDecimal(expected)) == 0, "Expected " + expected + ", got " + actual);
    }

    private static void check(boolean condition, String label) {
        if (!condition) throw new AssertionError(label);
    }
}
