-- Reports for the seeded household. Application callers must authorize the household first.
SET @household_id = 1;
SET @month_start = '2026-02-01';
SET @next_month = DATE_ADD(@month_start, INTERVAL 1 MONTH);

-- R01. February expenses by category (FR8). Expected: groceries 25, transport 120.
SELECT c.category_key, SUM(t.amount) AS expenses
FROM account a INNER JOIN txn t ON t.account_id = a.account_id
INNER JOIN category c ON c.category_id = t.category_id
WHERE a.household_id = @household_id AND t.txn_type = 'EXPENSE'
  AND t.txn_date >= @month_start AND t.txn_date < @next_month
GROUP BY c.category_id, c.category_key
ORDER BY c.category_key;

-- R02. Monthly income and expenses (FR8). Expected: Jan 0/45, Feb 2750/145.
SELECT DATE_FORMAT(t.txn_date, '%Y-%m') AS ledger_month,
       SUM(CASE WHEN t.txn_type = 'INCOME' THEN t.amount ELSE 0 END) AS income,
       SUM(CASE WHEN t.txn_type = 'EXPENSE' THEN t.amount ELSE 0 END) AS expenses
FROM account a INNER JOIN txn t ON t.account_id = a.account_id
WHERE a.household_id = @household_id
GROUP BY ledger_month
ORDER BY ledger_month;

-- R03. Budget versus actual (FR5/6). Expected spending: groceries 25, transport 120, utilities 0.
-- Keep expense and month filters in ON to preserve budgets with no transactions.
SELECT c.category_key, b.limit_amount, COALESCE(SUM(t.amount), 0.00) AS spent,
       ROUND(100 * COALESCE(SUM(t.amount), 0.00) / b.limit_amount, 2) AS used_percent
FROM budget b INNER JOIN category c ON c.category_id = b.category_id
LEFT JOIN account a ON a.household_id = b.household_id
LEFT JOIN txn t ON t.account_id = a.account_id AND t.category_id = b.category_id
    AND t.txn_type = 'EXPENSE' AND t.txn_date >= @month_start AND t.txn_date < @next_month
WHERE b.household_id = @household_id AND b.budget_month = @month_start
GROUP BY b.budget_id, c.category_key, b.limit_amount
ORDER BY c.category_key;

-- R04. Spending and current balance per account (FR3). Expected: bank 190/4660, savings 0/500.
SELECT a.account_id, a.account_name,
       COALESCE(SUM(CASE WHEN t.txn_type = 'EXPENSE' THEN t.amount ELSE 0 END), 0.00) AS expenses,
       a.opening_balance + COALESCE(SUM(
           CASE t.txn_type WHEN 'INCOME' THEN t.amount WHEN 'EXPENSE' THEN -t.amount ELSE 0 END
       ), 0.00) AS current_balance
FROM account a LEFT JOIN txn t ON t.account_id = a.account_id
WHERE a.household_id = @household_id
GROUP BY a.account_id, a.account_name, a.opening_balance
ORDER BY a.account_id;

-- R05. Categories strictly over budget (FR6). Expected: transport exceeds its limit by 20.
-- The alert threshold is reached at equality. This report asks about overspending.
SELECT c.category_key, b.limit_amount, SUM(t.amount) AS spent,
       SUM(t.amount) - b.limit_amount AS over_by
FROM budget b INNER JOIN category c ON c.category_id = b.category_id
INNER JOIN account a ON a.household_id = b.household_id
INNER JOIN txn t ON t.account_id = a.account_id AND t.category_id = b.category_id
WHERE b.household_id = @household_id AND b.budget_month = @month_start
  AND t.txn_type = 'EXPENSE' AND t.txn_date >= @month_start AND t.txn_date < @next_month
GROUP BY b.budget_id, c.category_key, b.limit_amount
HAVING SUM(t.amount) > b.limit_amount
ORDER BY c.category_key;
