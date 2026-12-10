# Assessment 2, Question 2 — Online Course Enrollment and Analytics Management System

This MySQL 8 exercise models student registrations, course enrollments, and payment attempts. It covers all 13 tasks in Question 2 and the seven criteria in its 50-mark rubric. [Official PDF, pages 3–6](<../../../Project-Docs/coding assessment QUESTIONS.pdf>)

## Files and run order

| File | Purpose |
| --- | --- |
| [schema.sql](schema.sql) | Four InnoDB tables, primary and foreign keys, unique email, checks, payment view, and enrollment search index. |
| [seed.sql](seed.sql) | Synthetic data with 10 students, 5 courses, 15 enrollments, and 15 payment rows. |
| [queries.sql](queries.sql) | Task reports, view output, indexed search and EXPLAIN, and incomplete-payment subquery. |
| [transactions.sql](transactions.sql) | Linked inserts and COMMIT, then a staged update and delete restored by ROLLBACK. |
| [Query-Output.txt](Query-Output.txt) | Actual MySQL output, negative-test statements and errors, and final state from a fresh connection. |

Use MySQL 8.0.16 or later so CHECK constraints are enforced. In PowerShell, enter the Question 2 directory and open the client with a configured practice login. The `training` login path is an example.

```powershell
Set-Location -LiteralPath 'Assessments HCL/Assessment-2/Question-2'
mysql --login-path=training --table
```

In the MySQL client, select a new practice schema. If the name already exists, choose a fresh name. Run each file once in this order and check for an error before proceeding. The queries precede the transaction demo so the baseline remains 15 enrollments.

```sql
CREATE DATABASE hcl_assessment2_q2_practice;
USE hcl_assessment2_q2_practice;
SOURCE schema.sql
SOURCE seed.sql
SOURCE queries.sql
SOURCE transactions.sql
```

To reproduce negative tests, run the INSERT statements recorded in the transcript individually after seeding. Each should fail with its recorded constraint error. To check the transaction from another connection, select the same practice schema and run:

```sql
SELECT e.enrollment_id, e.status, p.payment_id, p.amount, p.payment_status
FROM enrollment AS e
JOIN payment AS p ON p.enrollment_id = e.enrollment_id
WHERE e.enrollment_id = 1001;
```

Expected row `1001 | ENROLLED | 1001 | 20001.00 | SUCCESS`.

## Design and payment rules

```mermaid
erDiagram
    STUDENT ||--o{ ENROLLMENT : has
    COURSE ||--o{ ENROLLMENT : receives
    ENROLLMENT ||--o{ PAYMENT : records
```

An enrollment connects one student to one course. A payment attempt belongs to one enrollment, and an enrollment can have multiple attempts. Foreign keys keep orphaned rows out. Unique email protects student identity in the sample database. Amounts use `DECIMAL(10,2)`, course fees can be zero, and recorded payment amounts must be positive.

The PDF does not prescribe status values or partial-payment rules. This exercise treats any successful attempt as completing payment for an active or completed enrollment, and excludes cancelled enrollments from the incomplete-payment report. The report returns one row per qualifying enrollment so a student can appear more than once. `UNPAID` is a recorded status, while `NO_PAYMENT` identifies the absence of any payment row in the view. The view shows the latest attempt by payment date and ID. The revenue query sums successful transactions only. Partial-payment reconciliation is outside this exercise.

The index starts with student ID for the equality filter and follows it with the enrollment date for a date-range search. The sample EXPLAIN used the composite index with `type = range`. This verifies the plan for the fixture. Query latency on a larger dataset was not measured.

The COMMIT groups the new enrollment and payment as an atomic change. The foreign keys protect consistency. The update and delete are visible within their transaction before ROLLBACK restores both rows' earlier state. The fresh-connection check confirms committed visibility and the absence of the rolled-back changes. The exercise does not simulate a crash or concurrent writers.

## Official task audit

| Task | Verified result on MySQL 8.0.46 |
| --- | --- |
| 1. Create tables and constraints | Four tables created. Twelve invalid inserts were rejected across all four primary keys, the unique email, all three foreign keys, and all four CHECK constraints. |
| 2. Insert minimum sample records | Baseline counts were 10 students, 5 courses, 15 enrollments, and 15 payments. One enrollment deliberately lacks a payment, and another has a retry. |
| 3. Department filter with WHERE | Computing returned Asha, Ben, Farah, and Jai. |
| 4. Fee range with BETWEEN | Returned 5,000.00, 12,000.00, and 20,000.00. Excluded the fees immediately outside the range. |
| 5. Multiple courses with INNER JOIN | Asha and Ben each had 3 distinct courses. Charu and Dev each had 2. |
| 6. All students with LEFT JOIN | Returned 16 rows across all 10 students. Jai appeared with NULL enrollment and course. |
| 7. Course-wise GROUP BY and COUNT | Enrollment counts were 5, 4, 3, 3, and 0. |
| 8. More than 3 with HAVING | Returned the courses with 5 and 4 enrollments. Both courses with exactly 3 were excluded. |
| 9. Successful revenue with SUM | Baseline revenue was 93,997.00. The pending, failed, and unpaid rows did not contribute. |
| 10. Student-course payment view | All 15 enrollment rows matched expected names, dates, and statuses, including the successful retry and missing payment. |
| 11. Enrollment search index | SHOW INDEX confirmed both key columns. EXPLAIN chose the index, and the search returned enrollment IDs 1, 6, and 10. |
| 12. COMMIT and ROLLBACK | Committed the linked records for enrollment 1001. A later transaction temporarily cancelled it and removed its payment, then restored both on rollback. A separate connection found 16 enrollments, 16 payments, and 113,998.00 of successful revenue. |
| 13. Incomplete payment report | Returned enrollment IDs 2, 4, 14, 8, and 12, covering pending, failed, absent, and explicitly unpaid cases. The failed attempt followed by a success was excluded. |

## 50-mark rubric audit

| Criterion | Marks available | Evidence |
| --- | ---: | --- |
| Table creation and database design | 8 | Four typed tables, relationships, and explicit keys. |
| Data insertion and CRUD operations | 7 | Verified fixture counts and INSERT, SELECT, UPDATE, and DELETE in the transaction demo. |
| Joins and subqueries | 10 | INNER JOIN, LEFT JOIN, and a correlated NOT EXISTS subquery. |
| Aggregation and grouping | 8 | COUNT, SUM, GROUP BY, and the strict HAVING cutoff. |
| Views, indexes, and constraints | 7 | Verified view rows, index definition and plan, and all negative constraint tests. |
| Transactions and ACID implementation awareness | 5 | Verified commit, rollback, and post-transaction consistency. |
| Query correctness and output | 5 | Expected rows checked and actual MySQL output captured. |
| **Total available** | **50** | All criteria have implementation evidence. |

Verification used a temporary MySQL 8.0.46 instance on localhost port 33326. The four SQL files were executed in order through the MySQL client in batch mode. Assertions compared query rows, error codes, and transaction state against known results. [Verification transcript](Query-Output.txt)
