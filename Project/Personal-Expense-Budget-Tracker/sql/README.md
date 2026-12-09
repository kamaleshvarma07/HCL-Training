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
