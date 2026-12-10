-- Day 23 review examples. Run against a fresh PEBT schema with Day 19 seed and Day 21 constraints.
-- Only SELECTs against the preexisting schema. Scope is a fixed fixture household.

-- P3 baseline. WHERE removes the NULL rows produced by the outer join.
SELECT c.category_key, COALESCE(SUM(t.amount), 0.00) AS spent
FROM budget b
JOIN category c ON c.category_id = b.category_id
LEFT JOIN account a ON a.household_id = b.household_id
LEFT JOIN txn t ON t.account_id = a.account_id AND t.category_id = b.category_id
WHERE b.household_id = 1 AND b.budget_month = '2026-02-01'
  AND t.txn_type = 'EXPENSE' AND t.txn_date >= '2026-02-01' AND t.txn_date < '2026-03-01'
GROUP BY b.budget_id, c.category_key
ORDER BY c.category_key;

-- P3 correction. The existing view keeps the date and type filters in ON.
SELECT category_key, spent
FROM v_budget_status
WHERE household_id = 1 AND budget_month = '2026-02-01'
ORDER BY category_key;

-- P4 baseline. A single expense appears once for every tag.
SELECT c.category_key, SUM(t.amount) AS spent
FROM txn t
JOIN account a ON a.account_id = t.account_id
JOIN category c ON c.category_id = t.category_id
LEFT JOIN txn_tag tt ON tt.txn_id = t.txn_id
WHERE a.household_id = 1 AND t.txn_type = 'EXPENSE'
  AND t.txn_date >= '2026-02-01' AND t.txn_date < '2026-03-01'
GROUP BY c.category_id, c.category_key
ORDER BY c.category_key;

-- P4 correction. Use the same one-row-per-transaction join as reports.sql R01.
SELECT c.category_key, SUM(t.amount) AS spent
FROM txn t
JOIN account a ON a.account_id = t.account_id
JOIN category c ON c.category_id = t.category_id
WHERE a.household_id = 1 AND t.txn_type = 'EXPENSE'
  AND t.txn_date >= '2026-02-01' AND t.txn_date < '2026-03-01'
GROUP BY c.category_id, c.category_key
ORDER BY c.category_key;
