# Day 19 — CRUD Operations

Daily Plan row 20 assigns an employees exercise and executable MySQL scripts for JFS-20 PEBT. [Workbook](<../../Project-Docs/PROJECT LIST & RUBRICS (2).xlsx>)

## Hands-on workshop

Run [employees.sql](employees.sql) in an empty training schema. It creates five departments and 30 employees, answers 12 questions, and shows how a primary-key WHERE clause limits writes. Inspect the results around ROLLBACK to see the original salary and deleted sample row restored.

CREATE TABLE is data definition (DDL). INSERT, UPDATE, and DELETE modify rows (DML). SELECT reads rows. DECIMAL stores exact salary amounts, DATE stores hire dates, DATETIME records date and time, and BOOLEAN expresses an active flag in MySQL. BETWEEN includes both endpoints. Use IS NULL to find a missing bonus. ORDER BY puts rows in a predictable order before LIMIT returns a subset.

## PEBT project

Run [schema.sql](../../Project/Personal-Expense-Budget-Tracker/sql/schema.sql), [seed.sql](../../Project/Personal-Expense-Budget-Tracker/sql/seed.sql), then [queries.sql](../../Project/Personal-Expense-Budget-Tracker/sql/queries.sql) in a different empty schema. The tables follow the [Day 18 ER design](../Day-18/PEBT-ER-Diagram.md). Every table has at least 20 rows, including the two junctions and alerts. The CRUD demo inserts a disposable transaction and tag assignment, updates the transaction, then deletes it and commits. A separate transaction updates an existing entry and rolls back, demonstrating how atomic changes preserve sample data.

[MySQL execution steps](../../Project/Personal-Expense-Budget-Tracker/sql/README.md) · [Verification transcript](../Day-21/Verification-Output.txt)

Suggested commit message is `day-19: crud-operations`.
