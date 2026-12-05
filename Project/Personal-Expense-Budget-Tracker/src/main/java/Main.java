import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Optional;
import java.util.Scanner;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

import com.hcltraining.exception.InsufficientFundsException;
import com.hcltraining.exception.InvalidTransactionAmountException;
import com.hcltraining.model.Account;
import com.hcltraining.model.Transaction;
import com.hcltraining.model.Budget;
import com.hcltraining.model.RecurringRule;
import com.hcltraining.service.FinanceService;

public class Main {

    public static void main(String[] args) {
        FinanceService finance = new FinanceService();
        // Seed accounts come from a validated classpath CSV; an invalid file cannot partially load.
        try (var seed = Main.class.getResourceAsStream("/seed-accounts.csv")) {
            if (seed == null) throw new IllegalStateException("Missing seed-accounts.csv resource.");
            finance.loadSeedAccounts(new InputStreamReader(seed, StandardCharsets.UTF_8));
        } catch (IOException failure) {
            throw new IllegalStateException("Unable to load PEBT seed accounts.", failure);
        }
        try (Scanner sc = new Scanner(System.in)) {
            runMenu(sc, finance);
        } catch (InputEnded end) {
            System.out.println("Input cancelled. End of input. Exiting application...");
        }
    }

    private static void runMenu(Scanner sc, FinanceService finance) {
        boolean running = true;
        while (running) {
            System.out.println("\n===== PERSONAL EXPENSE & BUDGET TRACKER =====");
            System.out.println("1. Create Account");
            System.out.println("2. Manage Transactions");
            System.out.println("3. View Account Balance");
            System.out.println("4. Manage Recurring Transactions");
            System.out.println("5. Set Monthly Budget");
            System.out.println("6. View Budget Alerts");
            System.out.println("7. Import CSV");
            System.out.println("8. View Spending Insights");
            System.out.println("9. Exit");

            Optional<String> choiceText = prompt(sc, "Enter your choice: ");
            if (choiceText.isEmpty()) {
                System.out.println("End of input. Exiting application...");
                break;
            }
            final int choice;
            try {
                choice = Integer.parseInt(choiceText.orElseThrow().trim());
            } catch (NumberFormatException invalidChoice) {
                System.out.println("Invalid choice. Please enter a number.");
                continue;
            }

            switch (choice) {
                case 1:
                    createAccount(sc, finance);
                    break;
                case 2:
                    manageTransactions(sc, finance);
                    break;
                case 3:
                    viewBalance(sc, finance);
                    break;
                case 4:
                    manageRecurringTransactions(sc, finance);
                    break;
                case 5:
                    setMonthlyBudget(sc, finance);
                    break;
                case 6:
                    viewBudgetAlerts(sc, finance);
                    break;
                case 7:
                    importTransactionCsv(sc, finance);
                    break;
                case 8:
                    SpendingInsightsConsole.show(finance.getTransactions());
                    break;
                case 9:
                    System.out.println("Exiting application...");
                    running = false;
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    private static void createAccount(Scanner sc, FinanceService finance) {
        try {
            String name = requireInput(sc, "Account name: ");
            String type = requireInput(sc, "Account type: ");
            BigDecimal openingBalance = promptMoney(sc, "Opening balance: ");
            Account account = finance.createAccount(name, type, openingBalance);
            System.out.println("Created account " + account.getId() + " with opening balance "
                    + account.getBalance() + ".");
        } catch (IllegalArgumentException failure) {
            System.out.println(failure.getMessage());
        }
    }

    private static void manageTransactions(Scanner sc, FinanceService finance) {
        String firstAction = requireInput(sc,
                "Expense amount for account 1, or type 'manage' for transaction CRUD: ");
        if (!firstAction.trim().equalsIgnoreCase("manage")) {
            try {
                BigDecimal amount = parseMoney(firstAction);
                finance.createAndAddTransaction(1, "EXPENSE",
                        "General", amount, "Menu expense");
                System.out.println("Simulated expense recorded. Remaining balance: "
                        + finance.getAccount(1).getBalance());
            } catch (InsufficientFundsException | IllegalArgumentException failure) {
                System.out.println(failure.getMessage());
            }
            return;
        }

        boolean managing = true;
        while (managing) {
            System.out.println("\n--- Transactions ---");
            System.out.println("1. Add transaction");
            System.out.println("2. Edit transaction");
            System.out.println("3. Delete transaction");
            System.out.println("4. List transactions");
            System.out.println("5. Return to main menu");
            String choiceText = requireInput(sc, "Choose transaction action: ");
            final int action;
            try {
                action = Integer.parseInt(choiceText.trim());
            } catch (NumberFormatException invalidChoice) {
                System.out.println("Invalid transaction choice. Enter a number.");
                continue;
            }

            switch (action) {
                case 1 -> addTransaction(sc, finance);
                case 2 -> editTransaction(sc, finance);
                case 3 -> deleteTransaction(sc, finance);
                case 4 -> listTransactions(finance);
                case 5 -> managing = false;
                default -> System.out.println("Invalid transaction action.");
            }
        }
    }

    private static void addTransaction(Scanner sc, FinanceService finance) {
        try {
            int accountId = promptInt(sc, "Account ID: ");
            String type = requireInput(sc, "Type (INCOME/EXPENSE): ");
            BigDecimal amount = promptMoney(sc, "Amount: ");
            String category = requireInput(sc, "Category: ");
            String description = requireInput(sc, "Description: ");
            Transaction transaction = finance.createAndAddTransaction(accountId, type,
                    category, amount, description);
            Account account = finance.getAccount(accountId);
            System.out.println("Added transaction " + transaction.getId()
                    + ". Running balance: " + account.getBalance());
        } catch (InsufficientFundsException | IllegalArgumentException failure) {
            System.out.println(failure.getMessage());
        }
    }

    private static void editTransaction(Scanner sc, FinanceService finance) {
        try {
            int transactionId = promptInt(sc, "Transaction ID to edit: ");
            Transaction current = finance.getTransaction(transactionId);
            String type = requireInput(sc, "New type (INCOME/EXPENSE): ");
            BigDecimal amount = promptMoney(sc, "New amount: ");
            String category = requireInput(sc, "New category: ");
            String description = requireInput(sc, "New description: ");
            Transaction replacement = new Transaction(current.getId(), current.getAccountId(),
                    type, category, amount, current.getDate(), description);
            finance.editTransaction(transactionId, replacement);
            System.out.println("Edited transaction " + transactionId + ". Running balance: "
                    + finance.getAccount(current.getAccountId()).getBalance());
        } catch (InsufficientFundsException | IllegalArgumentException failure) {
            System.out.println(failure.getMessage());
        }
    }

    private static void deleteTransaction(Scanner sc, FinanceService finance) {
        try {
            int transactionId = promptInt(sc, "Transaction ID to delete: ");
            Transaction current = finance.getTransaction(transactionId);
            finance.deleteTransaction(transactionId);
            System.out.println("Deleted transaction " + transactionId + ". Running balance: "
                    + finance.getAccount(current.getAccountId()).getBalance());
        } catch (InsufficientFundsException | IllegalArgumentException failure) {
            System.out.println(failure.getMessage());
        }
    }

    private static void listTransactions(FinanceService finance) {
        if (finance.getTransactions().isEmpty()) {
            System.out.println("No transactions.");
            return;
        }
        for (Transaction transaction : finance.getTransactions()) {
            System.out.println("ID=" + transaction.getId() + ", account="
                    + transaction.getAccountId() + ", type=" + transaction.getType()
                    + ", amount=" + transaction.getAmount() + ", category="
                    + transaction.getCategory());
        }
    }

    private static void viewBalance(Scanner sc, FinanceService finance) {
        try {
            int accountId = promptInt(sc, "Account ID: ");
            Account account = finance.getAccount(accountId);
            System.out.println("Account " + account.getId() + " current balance: "
                    + account.getBalance());
        } catch (IllegalArgumentException failure) {
            System.out.println(failure.getMessage());
        }
    }

    private static void manageRecurringTransactions(Scanner sc, FinanceService finance) {
        try {
            int accountId = promptInt(sc, "Account ID: ");
            String type = requireInput(sc, "Type (INCOME/EXPENSE): ");
            BigDecimal amount = promptMoney(sc, "Amount: ");
            String category = requireInput(sc, "Category: ");
            int day = promptInt(sc, "Day of month (1-31): ");
            String startText = requireInput(sc, "Start date (YYYY-MM-DD): ");
            String description = requireInput(sc, "Description: ");
            RecurringRule rule = finance.addRecurringRule(accountId, type, category, amount,
                    day, LocalDate.parse(startText.trim()), description);
            System.out.println("Created recurring rule " + rule.getId() + ".");
            int count = finance.applyRecurringTransactions(LocalDate.now()).size();
            System.out.println("Applied " + count + " due occurrence(s); repeats are skipped.");
        } catch (InsufficientFundsException | java.time.DateTimeException
                 | IllegalArgumentException failure) {
            System.out.println(failure.getMessage());
        }
    }

    private static void setMonthlyBudget(Scanner sc, FinanceService finance) {
        try {
            String category = requireInput(sc, "Budget category: ");
            BigDecimal limit = promptMoney(sc, "Monthly limit: ");
            String monthText = requireInput(sc, "Month (YYYY-MM): ");
            Budget budget = finance.setMonthlyBudget(category, limit,
                    YearMonth.parse(monthText.trim()));
            System.out.println("Budget set: " + budget.getCategory() + " "+budget.getYear()+"-"
                    + String.format("%02d", budget.getMonth()) + " limit " + budget.getLimit());
        } catch (java.time.DateTimeException | IllegalArgumentException failure) {
            System.out.println(failure.getMessage());
        }
    }

    private static void viewBudgetAlerts(Scanner sc, FinanceService finance) {
        try {
            String monthText = requireInput(sc, "Month (YYYY-MM): ");
            YearMonth month = YearMonth.parse(monthText.trim());
            for (Budget budget : finance.getBudgets()) {
                if (budget.getYear() == month.getYear() && budget.getMonth() == month.getMonthValue()) {
                    String category = budget.getCategory();
                    var alerts = finance.getTriggeredBudgetAlerts(category, month);
                    var status = BudgetStatus.fromAlerts(alerts);
                    var message = switch (status) {
                        case WITHIN_BUDGET -> "Within budget";
                        case WARNING -> "Warning threshold reached";
                        case LIMIT_REACHED -> "Budget limit reached";
                    };
                    System.out.printf("""
                            %s spent %s / %s; alerts=%s
                              %s
                            """, category, finance.getMonthlyCategoryTotal(category, month),
                            budget.getLimit(), alerts, message);
                }
            }
        } catch (java.time.DateTimeException | IllegalArgumentException failure) {
            System.out.println(failure.getMessage());
        }
    }

    private enum BudgetStatus {
        WITHIN_BUDGET, WARNING, LIMIT_REACHED;

        private static BudgetStatus fromAlerts(java.util.List<Integer> alerts) {
            if (alerts.contains(Constants.BUDGET_LIMIT_PERCENT)) {
                return LIMIT_REACHED;
            }
            return alerts.contains(Constants.BUDGET_WARNING_PERCENT) ? WARNING : WITHIN_BUDGET;
        }
    }

    private static void importTransactionCsv(Scanner sc, FinanceService finance) {
        Optional<String> path = prompt(sc, "Transaction CSV path: ").filter(value -> !value.isBlank());
        if (path.isEmpty()) {
            System.out.println("CSV import cancelled.");
            return;
        }
        try {
            var file = java.nio.file.Path.of(path.orElseThrow().trim());
            int imported = finance.importTransactions(java.nio.file.Files.newBufferedReader(file)).size();
            System.out.println("Imported " + imported + " transaction(s).");
        } catch (java.io.IOException | IllegalArgumentException failure) {
            System.out.println("CSV import rejected. " + failure.getMessage());
        }
    }

    private static Optional<String> prompt(Scanner sc, String label) {
        System.out.print(label);
        return sc.hasNextLine() ? Optional.of(sc.nextLine()) : Optional.empty();
    }

    private static String requireInput(Scanner sc, String label) {
        return prompt(sc, label).orElseThrow(InputEnded::new);
    }

    private static int promptInt(Scanner sc, String label) {
        String text = requireInput(sc, label);
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException cause) {
            throw new IllegalArgumentException("Enter a whole number.", cause);
        }
    }

    private static BigDecimal promptMoney(Scanner sc, String label) {
        return parseMoney(requireInput(sc, label));
    }

    private static final class InputEnded extends RuntimeException {
        private static final long serialVersionUID = 1L;
    }

    private static BigDecimal parseMoney(String text) {
        try {
            return new BigDecimal(text.trim());
        } catch (NumberFormatException cause) {
            throw new InvalidTransactionAmountException("Enter a valid monetary amount.", cause);
        }
    }
}
