# PEBT SQL workshop

This is the MySQL 8.0.46 implementation of the [Day 18 PEBT design](../../../Daily-Tasks/Day-18/PEBT-ER-Diagram.md) for Days 19–21. Use three empty practice schemas. The scripts operate on the selected schema and assume each setup file is applied once. They contain no database drop or reset. MySQL DDL commits implicitly, so a failed setup is easiest to investigate in a fresh practice schema.

## Execute all three days

From the repository root in PowerShell, run the verifier with an executable path and a configured MySQL login path. Use a local MySQL account that can create schemas. The runner creates fresh names on every run and prints them. The login path keeps credentials out of the command. If the local practice instance has an account that connects without a password, pass `-User` and omit `-LoginPath`.

```powershell
& ./Daily-Tasks/Day-21/Verify-Sql.ps1 -Mysql 'C:/Program Files/MySQL/MySQL Server 8.0/bin/mysql.exe' -LoginPath training -Port 3306
```

For a manual run, start the MySQL client from the repository root and create unused practice schema names. If CREATE DATABASE reports that a name already exists, stop and choose another name before running scripts. The following is a MySQL client session. Execute `SOURCE` commands in the order shown, checking for errors after each file. Start the client with `--table` for interactive captures.

```sql
CREATE DATABASE hcl_practice_employees;
USE hcl_practice_employees;
SOURCE Daily-Tasks/Day-19/employees.sql;

CREATE DATABASE hcl_practice_shop;
USE hcl_practice_shop;
SOURCE Daily-Tasks/Day-20/ecommerce.sql;
SOURCE Daily-Tasks/Day-20/joins.sql;
SOURCE Daily-Tasks/Day-21/constraints.sql;
SOURCE Daily-Tasks/Day-21/cascade.sql;

CREATE DATABASE hcl_practice_pebt;
USE hcl_practice_pebt;
SOURCE Project/Personal-Expense-Budget-Tracker/sql/schema.sql;
SOURCE Project/Personal-Expense-Budget-Tracker/sql/seed.sql;
SOURCE Project/Personal-Expense-Budget-Tracker/sql/queries.sql;
SOURCE Project/Personal-Expense-Budget-Tracker/sql/reports.sql;
SOURCE Project/Personal-Expense-Budget-Tracker/sql/constraints.sql;
```

The two `constraint-tests.sql` files hold deliberately invalid inserts. Use the verifier or execute each insert individually after its Day 21 setup. An error is the expected result. The verifier submits one insert per connection inside a transaction and checks its MySQL error code.

## PEBT design choices

- Use `DECIMAL(12,2)` for money and map amounts to Java `BigDecimal`. The seed sets the session time zone to UTC for alert timestamps. DATE represents calendar days and the first day of a budget month.
- Keep the recurring rule and scheduled occurrence as a unique pair. The rule link uses RESTRICT to preserve posted history. Transaction-tag and budget-alert rows follow their parent with CASCADE.
- Household ID identifies the report scope. The Java persistence layer must authorize active membership and enforce that a tag assignment and the rule for a generated transaction belong to the ledger's household. Nonnegative derived balances require validating the account ledger as a transaction. These are cross-row rules. The Day 21 database exercises verify row constraints and foreign keys. CSV validation, authorization and dashboard performance remain application-level verification items.
- The Day 19 seed and disposable CRUD demo commit successful work. The separate rollback example cancels a change to a seeded transaction. MySQL transactions group related writes so a caller can commit all changes together or roll them back after an error.

[Day 19](../../../Daily-Tasks/Day-19/README.md) · [Day 20](../../../Daily-Tasks/Day-20/README.md) · [Day 21](../../../Daily-Tasks/Day-21/README.md)

## Day 22 expense posting

[transactions.sql](transactions.sql) defines `post_tagged_expense` for the existing MySQL schema. Posting an expense is the chosen concurrency-sensitive operation for FR2 and FR3. The procedure locks the account before reading its ledger, checks active household membership and available funds, and commits the ledger entry and tag together. Money stays in DECIMAL. A failure rolls back both writes and returns the original error.

Call the procedure with autocommit enabled and no open transaction. The user ID represents an already authenticated actor supplied by a trusted caller. The routine checks household access and the tag's scope. The Java console still uses in-memory repositories. For the account lock to protect the balance across operations, every future ledger writer must acquire the same account lock before reading and changing the ledger.

From the repository root, use a MySQL 8 practice login. Create a fresh PEBT schema and stop if the name already exists. Source the scripts in this order.

```sql
CREATE DATABASE hcl_day22_practice_pebt;
USE hcl_day22_practice_pebt;
SOURCE Project/Personal-Expense-Budget-Tracker/sql/schema.sql;
SOURCE Project/Personal-Expense-Budget-Tracker/sql/seed.sql;
SOURCE Project/Personal-Expense-Budget-Tracker/sql/constraints.sql;
SOURCE Project/Personal-Expense-Budget-Tracker/sql/transactions.sql;

CALL post_tagged_expense(2, 1, 1, 1, 60.00, '2026-03-01', 'day22 success');
CALL post_tagged_expense(1, 1, 1, 2, 20.00, '2026-03-01', 'day22 forced rollback');

SELECT t.description, t.amount, tt.tag_id
FROM txn t LEFT JOIN txn_tag tt USING (txn_id)
WHERE t.description IN ('day22 success', 'day22 forced rollback');

SELECT a.opening_balance + COALESCE(SUM(
    CASE t.txn_type WHEN 'INCOME' THEN t.amount ELSE -t.amount END
), 0.00) AS remaining_balance
FROM account a LEFT JOIN txn t USING (account_id)
WHERE a.account_id = 1 GROUP BY a.account_id, a.opening_balance;
```

The second call reports error 1644 because tag 2 belongs to another household. It fails after the ledger insert. On MySQL 8.0.46, only the 60.00 expense and its tag remained, and the balance stayed at 4600.00. The test also rejected an invited member, an unrelated user and a zero amount without changing the ledger or tags.

To reproduce the concurrency check after the preceding calls, use three clients on the same practice schema. In the first client, run `START TRANSACTION; SELECT account_id FROM account WHERE account_id = 1 FOR UPDATE;`. In each of the other clients, call the procedure for account 1 as user 1 with category 1, tag 1 and an amount of 3000.00. Use a distinct description for each call. Both wait for the first client to commit. After that commit, exactly one call succeeds and one reports insufficient funds. The verified final balance was 1600.00, with one new ledger entry and one new tag assignment. [Verification output](../../../Daily-Tasks/Day-22/Verification-Output.txt)
