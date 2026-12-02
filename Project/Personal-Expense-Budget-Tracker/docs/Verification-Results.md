# PEBT verification

## Day 10 · Memory Management

The initial offline build exited 1 because the clean plugin was unavailable in the sandbox cache. The subsequent Maven 3.9.16 command `mvn -B -f Project/Personal-Expense-Budget-Tracker/pom.xml clean package` exited 0, reported BUILD SUCCESS, and compiled 21 main sources and four harness sources with Java 21. It emitted no compiler warnings.

Executed each harness explicitly with `java -cp "target/classes;target/test-classes" HarnessName` from the PEBT classpath. All exited 0.

| Harness | Actual result |
|---|---|
| BusinessRulesHarness | PASS: invalid amounts, insufficient funds, and menu recovery |
| CollectionsIntegrationHarness | PASS: FR1 account creation, FR2 transaction CRUD, FR3 balances, IDs, and menu recovery |
| Day8BudgetIntegrationHarness | PASS: recurring occurrences, month-end dates, monthly category totals, and exact 80%/100% alerts |
| GenericsRepositoryHarness | PASS: generic CRUD operations, valid CSV seeds loaded, invalid CSV rejected without partial data |

## Day 11 · AI Integration (Core Java)

[Build and harness output](Day-11-PEBT-Run.txt) records Maven clean package and all five separately executed harnesses with exit code 0 and no compiler warnings. ImportInsightsHarness covers malformed headers and rows, invalid fields, funds rejection, rollback and ID continuity, escaped quotes, empty and multi-month reports, BigDecimal totals, recurring IDs, leap-year clamping, and duplicate prevention.

## Day 12 · Assessment 1

[Build and harness output](Day-12-PEBT-Run.txt) records another clean package and all five harness exits as 0. The [scripted demo](Day-12-Demo-Output.txt) also passed. It checked invalid menu input, account creation, transaction CRUD, balance, 80% and 100% alerts, recurrence, CSV import and spending insights. The build recorded no compiler warnings. The demo did not submit an assessment or assign marks.
