# Day 16 — Concurrency Essentials

The **Daily Plan**, row 17, calls for the Price Aggregator lab and a project `CompletableFuture` use case. The **Project Catalog**, JFS-20 row 23, defines monthly trends and category charts under FR8. Parallel monthly spending insights is the approved PEBT use case. Module 2 covers executors, futures, composition, and thread safety on pages 7–8. [Training workbook](<../../Project-Docs/PROJECT LIST & RUBRICS (2).xlsx>) · [Module 2 lecture notes](../../Project-Docs/Java_Full_Stack_Modules_2-5_Lecture_Materials.pdf#page=7)

## Hands-on lab

`PriceAggregator.java` fetches three simulated supplier prices sequentially, through an executor with `Callable` and `Future`, and through `CompletableFuture.allOf`. The middle supplier fails in all three runs. The async run uses `exceptionally` to record that supplier as unavailable while keeping the other two prices. The verified run took 4,552 ms sequentially, 2,020 ms with `Callable`, and 2,012 ms with `CompletableFuture`. All three reported the same lowest price, 95.50. [Lab source](PriceAggregator.java) · [Captured timings and prices](Run-Output.txt)

From this directory, run the standalone lab with JDK 21.

```powershell
$classes = '../../Project/Personal-Expense-Budget-Tracker/target/day16-lab'
New-Item -ItemType Directory -Force $classes | Out-Null
javac --release 21 -d $classes PriceAggregator.java
java -cp $classes PriceAggregator
```

## PEBT spending insights

Menu option **8. View Spending Insights** calls [SpendingInsightsConsole.java](../../Project/Personal-Expense-Budget-Tracker/src/main/java/SpendingInsightsConsole.java). It gives [SpendingInsights.java](../../Project/Personal-Expense-Budget-Tracker/src/main/java/com/hcltraining/service/SpendingInsights.java) a two-thread executor. Before submitting either task, the service takes one unmodifiable list snapshot. PEBT edits replace transaction entries on the console thread, and the workers read existing transaction values without touching the live ledger.

One task calculates monthly income and expense totals. The other groups expenses by month and category in one pass. Both work from the same snapshot and use the existing `BigDecimal` reductions, `YearMonth` grouping, and category normalization. `allOf` waits for both tasks. The console renders the charts only after both have succeeded. If a calculation fails, the future retains the original cause and the console reports the failure type before returning to the menu. The executor closes after each report.

Budget alerts continue to use the synchronous category totals and the standard 80% and 100% thresholds. The lab timings measure simulated supplier delays. The in-memory PEBT report is CPU work, and these checks measure correctness rather than a PEBT speedup or the eventual five-year dashboard target.

## Verification

The async harness verifies that two workers can run the report jobs at the same time, both jobs use the original snapshot after the caller changes its list, and monthly and category amounts exactly match the synchronous results. It also verifies that a failed category calculation produces no partial chart even when monthly totals succeed. The captured run includes Java 21 compilation, all seven PEBT harnesses, and the console CSV import and chart smoke test. [Async harness](../../Project/Personal-Expense-Budget-Tracker/src/test/java/AsyncSpendingInsightsHarness.java) · [PEBT verification output](PEBT-Run-Output.txt)

To reproduce the focused PEBT check, run these commands from the repository root.

```powershell
$project = 'Project/Personal-Expense-Budget-Tracker'
$classes = "$project/target/day16-17-verification"
New-Item -ItemType Directory -Force $classes | Out-Null
$sources = (Get-ChildItem "$project/src" -Recurse -Filter '*.java').FullName
javac --release 21 -d $classes $sources
java -cp "$classes;$project/src/main/resources" AsyncSpendingInsightsHarness
java -cp "$classes;$project/src/main/resources" Day8BudgetIntegrationHarness
```
