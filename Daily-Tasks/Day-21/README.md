# Day 21 — Views, Indexing & Constraints

Daily Plan row 22 assigns constraints, query plans, indexes and reporting views. [Workbook](<../../Project-Docs/PROJECT LIST & RUBRICS (2).xlsx>)

## Hands-on workshop

Run [constraints.sql](constraints.sql) on the seeded Day 20 e-commerce schema, then run [cascade.sql](cascade.sql). The order-date default, cascading order-line delete, supplier reference set to NULL and rollback are demonstrated with disposable rows. The verifier also checks that deleting a customer with orders is rejected. [constraint-tests.sql](constraint-tests.sql) is a separate set of deliberately invalid inserts.

PRIMARY KEY identifies a row. FOREIGN KEY requires an existing parent, UNIQUE prevents repeated values or value combinations, CHECK tests a row-level rule, and NOT NULL requires a value. DEFAULT supplies a value on omission. CASCADE deletes dependent rows, SET NULL removes an optional reference, and RESTRICT protects a referenced parent. A view saves a SELECT, so the order total reflects the current order lines each time it is queried.

## PEBT project

Run the PEBT [constraints.sql](../../Project/Personal-Expense-Budget-Tracker/sql/constraints.sql) once on the seeded Day 19 schema. It adds named checks for domain values, positive amounts, nonnegative opening balances, paired recurring occurrence fields, canonical category and tag keys, budget month format and alert thresholds. Day 19 already establishes entity keys, cardinalities and uniqueness. [PEBT constraint tests](../../Project/Personal-Expense-Budget-Tracker/sql/constraint-tests.sql) exercise both sets of protections. The view computes current 0%, 80% or 100% alert levels independently of first-trigger alert history.

- `ix_txn_account_date (account_id, txn_date)` matches equality on account followed by a date range for ledger reads. MySQL used this index and removed the filesort on the sample query.
- `ix_budget_household_month (household_id, budget_month, category_id)` groups budgets by household and month for a dashboard lookup. The existing unique key orders category before month. MySQL considered the new index and chose the existing key on the small fixture. EXPLAIN measures the plan selected for these data. Dashboard latency on five years of production-scale data remains unmeasured.

EXPLAIN shows estimated work. Compare `key`, `type`, and `Extra` before and after adding each B-tree index. In the shop exercise, the plan changed from the customer foreign-key index with a filesort to a range scan on the customer/date index without a filesort.

## Verification and screenshots

The [verification transcript](Verification-Output.txt) contains the MySQL 8.0.46 output, including all before/after plans, 35 shop and 87 PEBT invalid inserts rejected, view checks, and referential actions. The [shop screenshot](Explain-SHOP.png) and [PEBT screenshot](Explain-PEBT.png) capture windows displaying the actual MySQL client results from this transcript. To reproduce the screenshots, use fresh schemas and run the two Day 21 scripts in an interactive MySQL client or Workbench. Capture the displayed EXPLAIN results labeled BEFORE and AFTER. The [setup guide](../../Project/Personal-Expense-Budget-Tracker/sql/README.md) gives the commands and execution order.

Suggested commit message is `day-21: views-indexing-constraints`.
