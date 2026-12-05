# Day 17 — Modern Java and Immutable Collections

The **Daily Plan**, row 18, calls for the Shape & Invoice lab and a project refactor using records, a status type with a switch expression, and text-block notifications. Module 2 covers these features and the immutable collection and String APIs on pages 8–9. [Training workbook](<../../Project-Docs/PROJECT LIST & RUBRICS (2).xlsx>) · [Module 2 lecture notes](../../Project-Docs/Java_Full_Stack_Modules_2-5_Lecture_Materials.pdf#page=8)

## Hands-on lab

The sealed `Shape` interface permits the `Circle`, `Rectangle`, and `Triangle` records. Their compact constructors validate dimensions. The area switch deconstructs each record and covers all permitted types. The lab also formats an invoice email using a text block, strips Unicode whitespace from the name, rejects blank names, and verifies that adding to a `List.of` list throws `UnsupportedOperationException`. [ModernJavaLab.java](ModernJavaLab.java) · [Captured lab output](Run-Output.txt)

From this directory with JDK 21, compile and run the lab.

```powershell
$classes = '../../Project/Personal-Expense-Budget-Tracker/target/day17-lab'
New-Item -ItemType Directory -Force $classes | Out-Null
javac --release 21 -d $classes ModernJavaLab.java
java -cp $classes ModernJavaLab
```

## PEBT refactor

`FinanceService` uses records for the recurring occurrence key and the due occurrence. The key uses value equality on rule ID and date, so rerunning recurring processing still skips occurrences already posted. The budget menu derives its `BudgetStatus` enum from the existing threshold evaluator, uses an exhaustive switch expression to select the message, and formats the notification with a text block. At exactly 80% the threshold list is `[80]`. At exactly 100% it is `[80, 100]`, and the notification displays the limit status. This preserves catalog FR4–FR6 and the BigDecimal calculations required by NFR-P4 and Mandatory NFR-06. [FinanceService.java](../../Project/Personal-Expense-Budget-Tracker/src/main/java/com/hcltraining/service/FinanceService.java) · [Main.java](../../Project/Personal-Expense-Budget-Tracker/src/main/java/Main.java)

The regression harnesses cover recurring month-end processing, duplicate prevention, exact category totals, and spending at 79.99%, 80%, and 100%. The console smoke test confirms the wording and threshold list for all three statuses through the budget menu. [PEBT verification output](PEBT-Run-Output.txt) · [Project compilation and harness commands](../Day-16/README.md#verification)
