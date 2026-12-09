-- Apply to the Day 19 schema once. Run with valid data; MySQL DDL commits implicitly.
ALTER TABLE app_user
    ADD CONSTRAINT ck_user_email CHECK (CHAR_LENGTH(TRIM(email)) > 0 AND BINARY email = BINARY LOWER(TRIM(email))),
    ADD CONSTRAINT ck_user_name CHECK (CHAR_LENGTH(TRIM(display_name)) > 0);

ALTER TABLE household
    ADD CONSTRAINT ck_household_name CHECK (CHAR_LENGTH(TRIM(display_name)) > 0);

ALTER TABLE household_member
    ADD CONSTRAINT ck_member_role CHECK (member_role IN ('OWNER', 'MEMBER')),
    ADD CONSTRAINT ck_invitation CHECK (invitation_status IN ('INVITED', 'ACTIVE'));

ALTER TABLE account
    ADD CONSTRAINT ck_account_name CHECK (CHAR_LENGTH(TRIM(account_name)) > 0),
    ADD CONSTRAINT ck_account_type CHECK (account_type IN ('CASH', 'BANK', 'CARD')),
    ADD CONSTRAINT ck_opening_balance CHECK (opening_balance >= 0);

ALTER TABLE category
    ADD CONSTRAINT ck_category_key CHECK (CHAR_LENGTH(TRIM(category_key)) > 0 AND BINARY category_key = BINARY LOWER(TRIM(category_key)));

ALTER TABLE tag
    ADD CONSTRAINT ck_tag_name CHECK (CHAR_LENGTH(TRIM(tag_name)) > 0 AND BINARY tag_name = BINARY LOWER(TRIM(tag_name)));

ALTER TABLE recurring_rule
    ADD CONSTRAINT ck_rule_type CHECK (txn_type IN ('INCOME', 'EXPENSE')),
    ADD CONSTRAINT ck_rule_amount CHECK (amount > 0),
    ADD CONSTRAINT ck_rule_day CHECK (day_of_month BETWEEN 1 AND 31),
    ADD CONSTRAINT ck_rule_description CHECK (CHAR_LENGTH(TRIM(description)) > 0);

ALTER TABLE txn
    ADD CONSTRAINT ck_txn_type CHECK (txn_type IN ('INCOME', 'EXPENSE')),
    ADD CONSTRAINT ck_txn_amount CHECK (amount > 0),
    ADD CONSTRAINT ck_txn_occurrence CHECK ((recurring_rule_id IS NULL) = (scheduled_occurrence_date IS NULL));

ALTER TABLE budget
    ADD CONSTRAINT ck_budget_month CHECK (DAYOFMONTH(budget_month) = 1),
    ADD CONSTRAINT ck_budget_limit CHECK (limit_amount > 0);

ALTER TABLE alert
    ADD CONSTRAINT ck_threshold CHECK (threshold_percent IN (80, 100));

SELECT 'PEBT BEFORE REPORT INDEXES' AS phase;
EXPLAIN SELECT txn_id, txn_date, amount
FROM txn
WHERE account_id = 1 AND txn_date >= '2026-02-01' AND txn_date < '2026-03-01'
ORDER BY txn_date, txn_id;
EXPLAIN SELECT budget_id, category_id, limit_amount
FROM budget
WHERE household_id = 1 AND budget_month = '2026-02-01'
ORDER BY category_id;

-- Account equality followed by a date range supports an account ledger lookup.
CREATE INDEX ix_txn_account_date ON txn (account_id, txn_date);
-- The budget unique key puts category before month. This index supports a household/month lookup.
CREATE INDEX ix_budget_household_month ON budget (household_id, budget_month, category_id);

SELECT 'PEBT AFTER REPORT INDEXES' AS phase;
EXPLAIN SELECT txn_id, txn_date, amount
FROM txn
WHERE account_id = 1 AND txn_date >= '2026-02-01' AND txn_date < '2026-03-01'
ORDER BY txn_date, txn_id;
EXPLAIN SELECT budget_id, category_id, limit_amount
FROM budget
WHERE household_id = 1 AND budget_month = '2026-02-01'
ORDER BY category_id;

-- One row per budget. Join the ledger once through its owning account.
CREATE VIEW v_budget_status AS
SELECT b.budget_id, b.household_id, b.budget_month, c.category_key, b.limit_amount,
       COALESCE(SUM(t.amount), 0.00) AS spent,
       CASE
           WHEN COALESCE(SUM(t.amount), 0.00) >= b.limit_amount THEN 100
           WHEN COALESCE(SUM(t.amount), 0.00) >= b.limit_amount * 0.80 THEN 80
           ELSE 0
       END AS current_threshold
FROM budget b INNER JOIN category c ON c.category_id = b.category_id
LEFT JOIN account a ON a.household_id = b.household_id
LEFT JOIN txn t ON t.account_id = a.account_id AND t.category_id = b.category_id
    AND t.txn_type = 'EXPENSE' AND t.txn_date >= b.budget_month
    AND t.txn_date < DATE_ADD(b.budget_month, INTERVAL 1 MONTH)
GROUP BY b.budget_id, b.household_id, b.budget_month, c.category_key, b.limit_amount;

SELECT category_key, limit_amount, spent, current_threshold
FROM v_budget_status
WHERE household_id = 1 AND budget_month = '2026-02-01'
ORDER BY category_key;
