# Day 20 — Joins & Aggregations

Daily Plan row 21 assigns ten e-commerce queries and five PEBT business reports. [Workbook](<../../Project-Docs/PROJECT LIST & RUBRICS (2).xlsx>)

## Hands-on workshop

Run [ecommerce.sql](ecommerce.sql) and then [joins.sql](joins.sql) in a new training schema. Keep this schema for Day 21. The ten answers include a customer without orders, category revenue, average category order value, a staff self join and full product/supplier coverage. The full join emulation uses UNION ALL and includes only unmatched rows on the right branch, so each matching pair appears once.

WHERE filters input rows. HAVING filters grouped results. In an outer join, COUNT(*) counts the placeholder row and COUNT(order_id) skips the NULL ID, giving zero for a customer with no orders. Average category order value groups line items by category and order before averaging those subtotals. In the seed, Office averages 45.00 across four orders.

## PEBT project

Run [reports.sql](../../Project/Personal-Expense-Budget-Tracker/sql/reports.sql) after the Day 19 PEBT scripts. It returns February category spending, a monthly income and expense trend, budget use, per-account spending and balance, and categories above budget. The budget report includes a budget with zero spending. Household 1 spent 145.00 in February, with transport at 120.00 against a 100.00 limit. Joining the ledger through its account keeps each expense at its original grain. A tagged transaction with two tags still contributes once because these reports use the ledger directly.

[MySQL execution steps](../../Project/Personal-Expense-Budget-Tracker/sql/README.md) · [Verification transcript](../Day-21/Verification-Output.txt)

Suggested commit message is `day-20: joins-aggregations`.
