# Day 15 review preparation

**JFS-20 · Personal Expense & Budget Tracker.** Track income and expenses across accounts, keep balances current, set monthly category budgets, and review where spending goes.

Java 21 and Maven build an in-memory console application. `Main` handles input, `FinanceService` validates and updates the ledger, and typed `InMemoryRepository` instances index entities. The ledger preserves transaction order. The CSV reader stages rows before applying them. The threshold evaluator runs two Strategy lambdas. SpendingInsights uses collectors and exact BigDecimal arithmetic.

| Day | What to show or explain |
|---|---|
| 10 | Stack limits, reachable heap allocations, young GC, string allocation and Integer identity. The memory diagram follows queued transaction replay. |
| 11 | Codex prompt comparison, immutable identity, detached lists, atomic transaction CSV import and text charts. |
| 12 | Account/ledger and budget flows, five explicit checkpoint harnesses, all nine rubric criteria, and the local pre-refactor tag. |
| 13 | Composed predicates and the interface-based 80%/100% strategies used in the live application. |
| 14 | Collectors for summaries, category totals and budget ordering. The before-and-after demo output matched. |
| 15 | Optional lookup APIs, graceful EOF, and calendar and time-zone boundaries in the subscription exercise. |

## Build and run

From the PEBT directory:

```powershell
mvn -B clean package
java -cp target/classes Main
powershell -NoProfile -File docs/Run-Assessment-Demo.ps1
```

Run harnesses explicitly with `java -cp "target/classes;target/test-classes" HarnessName` in PowerShell. The [project verification log](Verification-Results.md) lists their results.

## Five-minute demonstration

1. **First minute.** Run the scripted demo or choose Create Account and open a cash account with 100.00. Under option 2, enter `manage`. Add 25.00 income and 8.00 Food expense. Edit the income to 30.00 and show balance 122.00. The script also adds and deletes a temporary transaction.
2. **Second minute.** Set a Food budget of 10.00 for the current month. View alerts at 8.00 to show `[80]`. Add 2.00 Food expense and view alerts again to show `[80, 100]`.
3. **Third minute.** Use option 4 to define a monthly Transit expense of 1.00 dated on the first of the current month. The console applies the due occurrence. Explain that the harness verifies multiple rules and rerun idempotency.
4. **Fourth minute.** Use option 7 with `docs/sample-transactions.csv` from the project directory. The sample uses the seeded account ID 1. The demo imported three rows, including 100.00 January income, 8.00 January expenses and 2.00 February expenses. Use option 8 to show those totals, bars, and category splits.
5. **Fifth minute.** Show that a rejected input returns to the menu. Explain that CSV rejection leaves balances and IDs intact. Exit with option 9.

The [sample file](sample-transactions.csv) contains demonstration data. See the [captured Day 15 demo](Day-15-Demo-Output.txt) for actual output.

## Functional requirement evidence

| Requirement | Evidence |
|---|---|
| FR1 Accounts | Demo creates an account with opening balance. CollectionsIntegrationHarness also verifies account creation. |
| FR2 Transaction CRUD | Demo and CollectionsIntegrationHarness cover add, edit, and delete. Invalid writes leave committed state intact. |
| FR3 Running balances | Demo shows 122.00 after editing and deleting. The ledger replays income and expenses using BigDecimal. |
| FR4 Recurring rules | Demo applies a due occurrence. ImportInsightsHarness checks distinct rule IDs, both rules surviving storage, leap-year clamping and duplicate prevention. |
| FR5 Monthly category budgets | Demo sets the budget and Day8BudgetIntegrationHarness checks month isolation and canonical category totals. |
| FR6 Alerts | Demo crosses 80% and 100%. The harness checks below 80%, exact 80%, and exact 100%. |
| FR7 Transaction CSV | Demo imports three rows. ImportInsightsHarness covers quoted data, invalid inputs, insufficient funds, atomicity and ID continuity. |
| FR8 Spending insights | Demo shows totals, trends and splits. ImportInsightsHarness covers multiple months and exact totals. OptionalConsoleHarness verifies an empty ledger. |

## Likely review questions

- **Why BigDecimal?** Decimal additions and threshold comparisons remain exact. Chart widths and displayed percentages are rounded at rendering.
- **How does import roll back?** The reader and service check every candidate before publishing the staged transactions and balances. The live ledger and ID counter stay untouched on a validation error.
- **Why List, Set, Queue and Map?** The ledger needs order, reserved IDs and applied occurrences need uniqueness, pending writes need FIFO, and repositories need indexed lookup.
- **Where is polymorphism used?** A BudgetAlertEvaluator invokes the same Strategy contract for lambdas supplying two threshold percentages.
- **Why Optional?** A valid ID can be absent. Optional exposes that case. Required lookups raise meaningful errors, and EOF cancels an incomplete action cleanly.
- **Period versus Duration?** A Period adds human calendar months and clamps month-end dates. A Duration measures elapsed seconds or hours between instants.
- **What does the tag identify?** `v1.0-core-java` points to the verified Day 12 commit before the modern Java changes.

This checkpoint stores data for the console session. Authentication, authorization, database persistence, web UI, CSV export, shared household workflows, and background scheduling remain future scope. Console CSV accepts one record per physical line. Trainer grading, the timed quiz, the Copilot-specific drill, and personal explanation and revision remain pending.
