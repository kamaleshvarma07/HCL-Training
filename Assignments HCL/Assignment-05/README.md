# Assignment 5 — SQL and Database

Design a relational database for student enrollments, write queries that answer course and student questions, and observe which changes survive a transaction. [Official Assignment PDF](<../../Project-Docs/Assignment (1).pdf>)

## Official requirements and verification

| # | Requirement | Observed result in MySQL 8.0.46 |
| --- | --- | --- |
| 1 | Design Student, Course, and Enrollment tables with primary keys and foreign-key relationships. | **PASS.** The tables were created. Duplicate enrollments and missing parent keys were rejected. |
| 2 | Insert at least ten student records and five course records. | **PASS.** The initial dataset contained 10 students, 5 courses, and 9 enrollments. |
| 3 | Write SELECT queries using WHERE, IN, BETWEEN, and LIKE. | **PASS.** Equality returned Asha. IN returned the three requested courses. BETWEEN returned six enrollments, including the endpoints 70.00 and 90.00. LIKE returned Asha and Arun. |
| 4 | Write INNER JOIN and LEFT JOIN queries to display student-course information. | **PASS.** INNER JOIN returned 9 enrollments. LEFT JOIN returned 11 rows, including Isha and Arun with NULL course and marks. |
| 5 | Use GROUP BY, HAVING, COUNT, and AVG to produce a course-wise report. | **PASS.** SQL Basics returned 3 and 86.67, Java Fundamentals 3 and 80.00, and Web Basics 2 and 30.00. Courses with one or zero enrollments were filtered out. The zero mark was included in the Web Basics average. |
| 6 | Demonstrate a transaction using COMMIT and ROLLBACK in a test database. | **PASS.** COMMIT kept Ben's updated 72.00 and Isha's new enrollment. The next transaction staged 99.00 for Ben and added Arun. ROLLBACK restored Ben's 72.00 and removed Arun's staged enrollment. A new connection confirmed the result. |

The official submission consists of a SQL script, schema diagram, query outputs, and brief explanations of normalization and transaction behavior. The diagram and explanations are below. [SQL script](assignment.sql) · [Captured query outputs and test results](Query-Output.txt)

## Schema diagram

```mermaid
erDiagram
    STUDENT ||--o{ ENROLLMENT : has
    COURSE ||--o{ ENROLLMENT : has

    STUDENT {
        INT student_id PK
        VARCHAR student_name
    }
    COURSE {
        INT course_id PK
        VARCHAR course_name
    }
    ENROLLMENT {
        INT student_id PK, FK
        INT course_id PK, FK
        DECIMAL marks
    }
```

Each enrollment belongs to one student and one course. A student or course may have zero or more enrollments. The enrollment key combines `student_id` and `course_id`, so the same pair can occur only once.

**Normalization.** Each cell holds a single value (1NF). Enrollment marks depend on the full student-course key (2NF). Student and course names depend on their own table's key, and there are no transitive dependencies among non-key columns in this design (3NF). Renaming a course therefore changes one course row.

**Transactions.** `START TRANSACTION` groups the update and insert as one unit in InnoDB. `COMMIT` saves both changes, and `ROLLBACK` discards both changes from the currently open transaction. The demonstration keeps schema creation outside the transactions because MySQL DDL can commit implicitly.

## Run on MySQL 8

No compilation is needed. From the repository root, open a MySQL client connected to a practice instance. For example, use `mysql --login-path=training --table` from PowerShell if you have configured that login path. Use a fresh database and choose a different name if creation reports a collision.

```sql
CREATE DATABASE hcl_assignment_05_practice;
USE hcl_assignment_05_practice;
SOURCE Assignments HCL/Assignment-05/assignment.sql
```

The script creates and seeds its tables in the selected database, runs the four filters and two joins, produces the report, and demonstrates both transaction outcomes. For an example, the input `marks BETWEEN 70.00 AND 90.00` returns both Ben's initial 70.00 and Asha's 90.00, along with four intermediate marks.

To verify the committed state, reconnect to the same practice database and run:

```sql
SELECT student_id, course_id, marks
FROM enrollment
WHERE (student_id, course_id) IN ((2, 101), (9, 104), (10, 105))
ORDER BY student_id, course_id;
```

Expected rows are `(2, 101, 72.00)` and `(9, 104, 84.00)`. The output file also lists the exact invalid INSERT statements and the errors MySQL returned. Run each invalid statement separately in the practice schema. A duplicate pair, a nonexistent student, a nonexistent course, marks below 0 or above 100, and NULL marks all failed. The enrollment count remained 10. [Recorded output](Query-Output.txt)

## Files and test environment

- [assignment.sql](assignment.sql) creates the schema, loads the sample dataset, and runs all required queries and transaction steps.
- [Query-Output.txt](Query-Output.txt) records the actual output and errors from the assignment run.
- [README.md](README.md) contains the requirement audit, diagram, explanations, and run instructions.

Verification used MySQL 8.0.46 on a temporary localhost instance. The script was sent to `mysql.exe --no-defaults --host=127.0.0.1 --port=33325 --user=root --batch --raw --skip-column-names hcl_assignment_05_verified` via standard input. All 11 output sections were compared against expected rows. No assignment requirements remain incomplete.
