# Day 24 — Assessment 2 — SQL Checkpoint

**Status — SQL verified locally. Official assessment completion remains unverified.**

The [local workbook](<../../Project-Docs/PROJECT LIST & RUBRICS (2).xlsx>) lists the checkpoint as item 23 in TOC. Daily Plan row 25 follows Day 23 AI Integration and defines this Day 24 task. This workbook has no separate SCHEDULE sheet. The workbook is untracked and may be unavailable on GitHub.

- **Hands-on** — 2.5-hour practical using the project schema and ten trainer-supplied business questions. Review normalisation, joins, aggregation, constraints and transactions.
- **Project** — “Final schema + queries committed.” Deliver `schema.sql`, `seed.sql` and `queries.sql`. The suggested commit is `day-24: assessment-2`, pending review.
- **Done when** — marked on the 100-point A2 rubric (RUBRICS rows 17–29).

## Daily task evidence

The [existing Assessment 2](../../Assessments%20HCL/Assessment-2/) contains [Question 1, Java analytics](../../Assessments%20HCL/Assessment-2/Question-1/README.md) and [Question 2, MySQL course enrollment](../../Assessments%20HCL/Assessment-2/Question-2/README.md). The SQL submission matches the local origin/main snapshot at review time. Its README describes 13 tasks worth 50 marks. The [transcript](../../Assessments%20HCL/Assessment-2/Question-2/Query-Output.txt) and [18 screenshots](../../Assessments%20HCL/Assessment-2/Question-2/Output%20screenshots/) accompany the scripts.

On an isolated MySQL 8.0.46 instance, I created the empty database `hcl_assessment2` named by the scripts and ran [schema](../../Assessments%20HCL/Assessment-2/Question-2/schema.sql), [seed](../../Assessments%20HCL/Assessment-2/Question-2/seed.sql), [queries](../../Assessments%20HCL/Assessment-2/Question-2/queries.sql) and [transactions](../../Assessments%20HCL/Assessment-2/Question-2/transactions.sql) in order. The supplied scripts select that database explicitly. Use a disposable instance for reproduction.

- Baseline counts were 10 students, 5 courses, 15 enrollments and 15 payments. The indexed range search returned enrollment IDs 1, 6 and 10. The incomplete-payment report returned 2, 4, 14, 8 and 12.
- Enrollment 1001 and its payment committed together. Rollback restored ENROLLED and SUCCESS after cancellation and deletion. A fresh connection showed 16 payments and successful revenue of 113,998.00.
- The transcript records negative constraint tests. They were not repeated here. The submission does not establish the timed conditions, ten trainer questions for JFS-20, or an official A2 score. No replacement assessment questions were created.

## PEBT implementation

The three new files are this README and the two Day 24 SQL files below. The shared seed already satisfies the minimum of 20 rows per table. Day 21 checks the exact output of the original CRUD script, so the Day 24 scripts use MySQL client `SOURCE` commands to preserve earlier exercises.

| File | Role |
| --- | --- |
| [Day 24 schema.sql](../../Project/Personal-Expense-Budget-Tracker/sql/Day-24/schema.sql) | Loads [tables and relationships](../../Project/Personal-Expense-Budget-Tracker/sql/schema.sql), [checks, indexes and budget view](../../Project/Personal-Expense-Budget-Tracker/sql/constraints.sql) and the [tagged expense procedure](../../Project/Personal-Expense-Budget-Tracker/sql/transactions.sql). |
| [Existing seed.sql](../../Project/Personal-Expense-Budget-Tracker/sql/seed.sql) | Loads synthetic INR data, active and invited members, recurring entries, budgets and alerts in a transaction. |
| [Day 24 queries.sql](../../Project/Personal-Expense-Budget-Tracker/sql/Day-24/queries.sql) | Runs [CRUD and filtering](../../Project/Personal-Expense-Budget-Tracker/sql/queries.sql) and [reports](../../Project/Personal-Expense-Budget-Tracker/sql/reports.sql), then compares months, calculates repeated purchase averages, checks the view and rolls back a tagged fare correction. |

Each transaction has scalar values (1NF). Membership roles depend on the complete household/user pair (2NF). Category names live in the category table, avoiding a transitive dependency in transactions (3NF). Balances derive from opening balance plus income less expenses. Money uses DECIMAL(12,2). The seed sets UTC for timestamps.

### Reproduce from the repository root

Use the MySQL 8.0.16+ command-line client with a practice account permitted to create a database, view and routine. In PowerShell, adjust the installation path and user as needed.

```powershell
& 'C:/Program Files/MySQL/MySQL Server 8.0/bin/mysql.exe' -u training -p --table
```

Run one command at a time. Stop on any error. Choose a new database name if it already exists. Setup and seeding run once per empty database. The schema script prints plans and an empty view result before seeding.

```sql
CREATE DATABASE pebt_day24_practice;
USE pebt_day24_practice;
SOURCE Project/Personal-Expense-Budget-Tracker/sql/Day-24/schema.sql
SOURCE Project/Personal-Expense-Budget-Tracker/sql/seed.sql
SOURCE Project/Personal-Expense-Budget-Tracker/sql/Day-24/queries.sql
```

Run this optional commit check once **after** the reports. It changes the fixture. Reconnect to the same database to verify the joined row.

```sql
CALL post_tagged_expense(1, 1, 1, 1, 18.00, '2026-02-20', 'Test');
SELECT t.amount, tt.tag_id FROM txn t JOIN txn_tag tt USING (txn_id)
WHERE t.description = 'Test';
```

### Observed results on MySQL 8.0.46

| Check | Result |
| --- | --- |
| Dependencies and data | 14 foreign keys. Users, households, categories and recurring rules each had 20 rows. Memberships 22, accounts 21, tags 21, transactions 25, transaction-tag links 23, budgets 22 and alerts 21. |
| Index plans before seeding | EXPLAIN chose ix_txn_account_date for the account/date range. For household/month it considered ix_budget_household_month and selected uq_budget_scope. |
| Household 1 | February income 2,750.00 and expenses 145.00. Bank balance 4,660.00 and savings 500.00. |
| Joins and aggregation | The LEFT JOIN plus unmatched RIGHT JOIN rows combined with UNION ALL showed groceries 45.00 in January and 25.00 in February. Transport appeared only in February with two purchases totaling 120.00 and averaging 60.00. |
| Budget view | Transport reached the 100% threshold and exceeded its limit by 20.00. Utilities remained visible with zero spending. |
| Transactions and rerun | The fare changed from 20.00 to 22.00 and lost its commute tag. Rollback restored 20.00 and the tag. Two query runs returned identical rows. The practice insert advances AUTO_INCREMENT even after deletion. The separate commit check returned 4,642.00 remaining and a new connection found 18.00 with tag 1. |
| Java regression | Compiled with javac and ran all seven existing harnesses with assertions and src/main/resources on the classpath. All passed. |

The procedure groups the expense and tag into one atomic write. Membership checks and foreign keys protect consistency. It locks the account before checking funds under REPEATABLE READ. READ COMMITTED refreshes the snapshot per consistent read, READ UNCOMMITTED permits dirty reads, and SERIALIZABLE restricts concurrent access further. The fresh connection verifies committed visibility. Crash durability and concurrent writers were not tested.

The fixed household reports assume an authorized caller. These checks do not establish application-wide access control, five-year dashboard latency or full NFR compliance. [Day 23 Copilot validation](../Day-23/Copilot-Validation.md) and the [PEBT AI log](../../Project/Personal-Expense-Budget-Tracker/AI-USAGE.md) record separate earlier work. Trainer acceptance of that evidence remains unverified.
