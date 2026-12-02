import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;

import com.hcltraining.service.FinanceService;

public final class OptionalConsoleHarness {
    public static void main(String[] args) throws Exception {
        var finance = new FinanceService();
        var account = finance.createAccount("Test account", "Cash", BigDecimal.TEN);
        check(finance.findAccountById(account.getId()).orElseThrow() == account, "present account");
        check(finance.findAccountById(100).isEmpty(), "missing account");
        check(finance.findTransactionById(100).isEmpty(), "missing transaction");
        var transaction = finance.createAndAddTransaction(account.getId(), "EXPENSE",
                "Food", BigDecimal.ONE, "Sample");
        check(finance.findTransactionById(transaction.getId()).orElseThrow() == transaction,
                "present transaction");
        finance.deleteTransaction(transaction.getId());
        check(finance.findTransactionById(transaction.getId()).isEmpty(), "deleted transaction");
        reject(() -> finance.findAccountById(0), "Account ID must be positive");
        reject(() -> finance.getTransaction(100), "Transaction not found: 100");
        reject(() -> finance.getAccount(100), "Account not found: 100");
        expectMenu("", "End of input");
        expectMenu("1\nDraft\nCash\n", "Input cancelled", "End of input");
        expectMenu("2\nmanage\n1\n1\nEXPENSE\n", "Input cancelled", "End of input");
        expectMenu("5\nFood\n10\n", "Input cancelled", "End of input");
        expectMenu("7\n\n3\n0\n3\n1\n9\n",
                "CSV import cancelled", "Account ID must be positive", "current balance: 500.00");
        expectMenu("5\nFood\n10\n2026-13\n9\n", "2026-13", "Exiting application");
        expectMenu("8\n9\n", "No transactions to report", "Exiting application");
        System.out.println("PASS: Optional lookup, missing/invalid IDs, EOF, cancellation, date recovery, and empty charts");
    }

    private static void expectMenu(String input, String... expected) throws Exception {
        var originalIn = System.in;
        var originalOut = System.out;
        var bytes = new ByteArrayOutputStream();
        try (PrintStream output = new PrintStream(bytes, true, StandardCharsets.UTF_8)) {
            System.setIn(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)));
            System.setOut(output);
            Main.main(new String[0]);
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }
        String console = bytes.toString(StandardCharsets.UTF_8);
        for (String message : expected) {
            check(console.contains(message), "Missing output: " + message);
        }
    }

    private static void reject(Runnable action, String reason) {
        try {
            action.run();
            throw new AssertionError("Expected " + reason);
        } catch (IllegalArgumentException expected) {
            check(expected.getMessage().contains(reason), reason);
        }
    }

    private static void check(boolean condition, String subject) {
        if (!condition) throw new AssertionError(subject);
    }
}
