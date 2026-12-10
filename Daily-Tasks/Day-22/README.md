# Day 22 — Transactions

The official workbook calls the task sheet **Daily Plan**. Row 23 (columns D–K) identifies this as Day 22 through the Git commit entry. The TOC groups lecture topics by date. [Official workbook](<../../Project-Docs/PROJECT LIST & RUBRICS (2).xlsx>)

- **Topic and concepts** — Transactions, COMMIT, ROLLBACK and isolation-level awareness. Study atomicity, consistency, isolation, durability, autocommit, START TRANSACTION, SAVEPOINT, and dirty, non-repeatable and phantom reads.
- **Daily task** — Commit a bank transfer, force a failure and roll back, then reproduce a lost update in two MySQL sessions and fix it with SELECT … FOR UPDATE.
- **PEBT task** — Write the transaction for the project's most critical concurrency-sensitive operation and demonstrate rollback. [Expense posting and reproduction steps](../../Project/Personal-Expense-Budget-Tracker/sql/README.md#day-22-expense-posting)
- **Deliverable** — transactions.sql + two-session screenshots. **Done when** — Rollback leaves data consistent.
- **Git commit** — `day-22: transactions`

## Bank transfer

Start the MySQL 8 client from the repository root with a configured practice login, for example `mysql --login-path=training --table`. Use a fresh schema. If CREATE DATABASE reports a name collision, choose a different name before sourcing anything.

```sql
CREATE DATABASE hcl_day22_practice_bank;
USE hcl_day22_practice_bank;
SOURCE Daily-Tasks/Day-22/transactions.sql;
```

The first transfer moves 30.00 from account 1 to account 2 and commits. The second debits 20.00 before an intentionally invalid credit-side statement violates the balance CHECK. MySQL rejects the statement, then the procedure's error handler rolls back the transaction, including the debit. The savepoint run cancels an extra 5.00 adjustment, displays the intermediate balances and rolls back the entire example.

| MySQL 8.0.46 check | Account 1 | Account 2 | Result |
| --- | ---: | ---: | --- |
| Transfer committed | 70.00 | 80.00 | PASS |
| Forced failure fully rolled back | 70.00 | 80.00 | PASS |
| Partial rollback to savepoint | 60.00 | 90.00 | PASS |
| Full rollback after savepoint example | 70.00 | 80.00 | PASS |

Atomicity keeps the debit and credit together. Consistency preserves the balance rule and the total of 150.00. Isolation governs how concurrent sessions see or change data. Durability means committed data survives a failure, such as a restart. This lab verifies committed values across transactions. With MySQL's default autocommit, standalone statements commit individually. START TRANSACTION groups statements until COMMIT or ROLLBACK.

## Reproduce the lost update and fix

Open two MySQL clients connected to the same fresh bank practice schema. Run these numbered steps in order. Each experiment uses a separate seeded account at 100.00.

| Step | Session | SQL |
| --- | --- | --- |
| 1 | A | `START TRANSACTION; SELECT balance FROM bank_account WHERE account_id = 3;` |
| 2 | B | `START TRANSACTION; SELECT balance FROM bank_account WHERE account_id = 3;` |
| 3 | A | `UPDATE bank_account SET balance = 110.00 WHERE account_id = 3; COMMIT;` |
| 4 | B | `UPDATE bank_account SET balance = 120.00 WHERE account_id = 3; COMMIT;` |
| 5 | A | `SELECT balance FROM bank_account WHERE account_id = 3;` |
| 6 | A | `START TRANSACTION; SELECT balance FROM bank_account WHERE account_id = 4 FOR UPDATE;` |
| 7 | B | `START TRANSACTION; SELECT balance FROM bank_account WHERE account_id = 4 FOR UPDATE;` |
| 8 | A | While B waits, run `UPDATE bank_account SET balance = 110.00 WHERE account_id = 4; COMMIT;` |
| 9 | B | Read the returned 110.00, then run `UPDATE bank_account SET balance = 130.00 WHERE account_id = 4; COMMIT;` |
| 10 | B | `SELECT balance FROM bank_account WHERE account_id = 4;` |

In steps 1–5, both sessions calculate from 100.00. B writes its stale 120.00 and overwrites A's addition of 10.00. In steps 6–10, B waits for A's row lock, reads 110.00, then adds 20.00. Both results matched on MySQL 8.0.46, and the InnoDB lock wait was observed before A committed.

A dirty read sees an uncommitted value. A non-repeatable read sees a row change between reads in one transaction. A phantom read changes the set of rows matching a predicate. MySQL offers READ UNCOMMITTED, READ COMMITTED, REPEATABLE READ and SERIALIZABLE. The sessions used the default REPEATABLE READ. SELECT … FOR UPDATE acquires a row lock before the read-modify-write decision, which is what prevents the lost update in this lab.

The screenshots show independently captured MySQL client transcripts displayed in windows. The text transcript includes the bank and PEBT verification results from an isolated MySQL 8.0.46 instance. [Session A](MySQL-Session-A.png) · [Session B](MySQL-Session-B.png) · [Verification output](Verification-Output.txt)
