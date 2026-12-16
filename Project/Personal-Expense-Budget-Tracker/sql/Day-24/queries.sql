-- MySQL client from repository root. Use only the unmodified practice seed.
-- Reuse the CRUD demo and household 1 reports, including the month boundaries.
SOURCE Project/Personal-Expense-Budget-Tracker/sql/queries.sql
SOURCE Project/Personal-Expense-Budget-Tracker/sql/reports.sql

-- Reconcile January and February expenses, including categories in only one month.
-- Aggregate before joining so multiple purchases cannot multiply each other.
WITH monthly AS (
    SELECT t.category_id, MONTH(t.txn_date) AS month_no, SUM(t.amount) AS spent
    FROM account a
    JOIN txn t ON t.account_id = a.account_id
    WHERE a.household_id = @household_id AND t.txn_type = 'EXPENSE'
      AND t.txn_date >= '2026-01-01' AND t.txn_date < '2026-03-01'
    GROUP BY t.category_id, MONTH(t.txn_date)
),
jan AS (SELECT category_id, spent FROM monthly WHERE month_no = 1),
feb AS (SELECT category_id, spent FROM monthly WHERE month_no = 2),
-- MySQL full outer join emulation. The second branch adds only February-only rows.
comparison AS (
    SELECT j.category_id, j.spent AS january, f.spent AS february
    FROM jan j LEFT JOIN feb f ON f.category_id = j.category_id
    UNION ALL
    SELECT f.category_id, NULL, f.spent
    FROM jan j RIGHT JOIN feb f ON f.category_id = j.category_id
    WHERE j.category_id IS NULL
)
SELECT c.category_key, COALESCE(m.january, 0.00) AS january,
       COALESCE(m.february, 0.00) AS february
FROM comparison m JOIN category c ON c.category_id = m.category_id
ORDER BY c.category_key;

-- Repeated expenses by category for the reporting month.
SELECT c.category_key, COUNT(*) AS purchases, SUM(t.amount) AS total,
       ROUND(AVG(t.amount), 2) AS average_purchase
FROM account a
JOIN txn t ON t.account_id = a.account_id
JOIN category c ON c.category_id = t.category_id
WHERE a.household_id = @household_id AND t.txn_type = 'EXPENSE'
  AND t.txn_date >= @month_start AND t.txn_date < @next_month
GROUP BY c.category_id, c.category_key
HAVING COUNT(*) > 1
ORDER BY c.category_key;

-- Read the view after loading the seed, including unused budgets.
SELECT category_key, spent, current_threshold
FROM v_budget_status
WHERE household_id = @household_id AND budget_month = @month_start
ORDER BY category_key;

-- Undo a correction to both the bus fare and its commute tag.
START TRANSACTION;
UPDATE txn SET amount = 22.00 WHERE txn_id = 23 AND account_id = 1;
DELETE FROM txn_tag WHERE txn_id = 23 AND tag_id = 21;
SELECT amount, EXISTS(SELECT 1 FROM txn_tag WHERE txn_id = 23 AND tag_id = 21) AS tagged
FROM txn WHERE txn_id = 23;
ROLLBACK;
SELECT amount, EXISTS(SELECT 1 FROM txn_tag WHERE txn_id = 23 AND tag_id = 21) AS tagged
FROM txn WHERE txn_id = 23;
