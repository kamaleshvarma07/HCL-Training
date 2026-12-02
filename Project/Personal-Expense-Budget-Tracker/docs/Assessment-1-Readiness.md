# Assessment 1 readiness

JFS-20 Personal Expense & Budget Tracker runs as a Java 21 Maven console application. Accounts, ledger, budgets, recurring rules and occurrence history live for the session.

## Build and demonstrate

From PEBT, run `mvn -B clean package`. Run `java -cp target/classes Main` for manual menu use, or `powershell -NoProfile -File docs/Run-Assessment-Demo.ps1` for the scripted sequence. See the captured [console output](Day-12-Demo-Output.txt).

The first flow creates an account with 100.00, records income and expense, edits income, deletes a temporary expense and queries the 122.00 balance. The second sets a Food budget of 10.00 for the current month, shows 80% at 8.00, then shows both thresholds when the second expense brings the total to 10.00. The demo then creates and applies a recurring expense, imports sample CSV and displays the reports. The sample dates are fixed while the budget and recurrence demo uses today's month.

## Rubric evidence

| Criterion | Weight | Evidence and limits |
|---|---:|---|
| OOP design | 15 | Encapsulated Account, Transaction and Budget models, BaseEntity hierarchy, services, and console layer. FinanceService still coordinates several flows. |
| Inheritance and polymorphism | 15 | BaseEntity inheritance, User/Admin role override, generic repository implementation, and overloaded createAndAddTransaction. The threshold Strategy exists separately from the active threshold flow before Day 13. |
| Exception handling | 15 | Checked InsufficientFundsException, unchecked InvalidTransactionAmountException, preserved causes, CSV row messages and try-with-resources. BusinessRulesHarness checks recovery. |
| Collections Framework | 15 | Ordered ledger List, Sets for reserved IDs and applied recurrences, FIFO Queue, Map-backed repositories, and two comparator chains. CollectionsIntegrationHarness checks ordering and rollback. |
| Generics | 10 | CrudRepository and InMemoryRepository reuse across entities. GenericsRepositoryHarness tests CRUD and atomic seeding. The Day 9 standalone exercise supplies bounds and wildcards. |
| Language fundamentals and correctness | 10 | Console walkthrough and harnesses cover both core flows, normal and invalid input, exact thresholds, and unchanged balances on rejected writes. |
| Code quality and memory awareness | 10 | The Day 10 lab and project memory diagram are available for personal explanation. |
| Git and Maven hygiene | 5 | Maven package succeeds with Java 21. Sources and test harnesses use the standard layout. The checkpoint commits, tag, and submission await approval. |
| AI review | 5 | Codex drafts, issues, corrections, and actual executions are recorded in AI-USAGE.md and the Day 11 review table. Copilot evidence remains pending. |

The rubric weights total 100. Trainer grading and personal completion of the timed quiz remain pending. Authentication, persistence, web UI, background scheduling, export, and shared-household workflows remain future scope.
