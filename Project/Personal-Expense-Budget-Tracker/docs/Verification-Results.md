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

## Day 13 · Functional Programming

FilterEngine compiled with lint and ran successfully without warnings. The [PEBT build and five harnesses](Day-13-PEBT-Run.txt) exited 0. The budget harness exercised the new active Strategy path below 80%, at 80%, and at 100%.

## Day 14 · Streams API

The first SalesAnalytics run exited 1 because the selected customer had only pending orders. After changing the assertion to target a customer with paid orders, lint compilation and execution exited 0. [The build and five harnesses](Day-14-PEBT-Run.txt) passed. The [before](Day-14-Reports-Before.txt) and [after](Day-14-Reports-After.txt) captures matched line for line for the budget and insights reports.

## Day 15 · Optional & Date/Time

SubscriptionCalculator lint compilation and execution exited 0 without warnings. The [final Maven clean package and all six harnesses](Day-15-PEBT-Run.txt) exited 0 without compiler warnings. OptionalConsoleHarness covered lookup, invalid IDs, invalid dates, EOF, cancellation, and empty insights. ImportInsightsHarness repeated the atomic import, exact reports, and multi-rule checks. The [final console demo](Day-15-Demo-Output.txt) passed the complete checkpoint sequence.
