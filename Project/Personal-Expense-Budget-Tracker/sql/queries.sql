-- Run against a fresh, seeded practice database.
-- Add a transaction and a tag assignment as one atomic operation.
START TRANSACTION;
INSERT INTO txn (txn_id, account_id, category_id, txn_type, amount, txn_date, description)
VALUES (990019, 1, 1, 'EXPENSE', 18.00, '2026-02-20', 'Practice groceries');
INSERT INTO txn_tag (txn_id, tag_id) VALUES (990019, 1);
SELECT txn_id, amount FROM txn WHERE txn_id = 990019; -- 18.00
UPDATE txn SET amount = 19.00 WHERE txn_id = 990019 AND account_id = 1;
SELECT txn_id, amount FROM txn WHERE txn_id = 990019; -- 19.00
DELETE FROM txn WHERE txn_id = 990019 AND account_id = 1;
SELECT COUNT(*) AS remaining FROM txn WHERE txn_id = 990019; -- 0
SELECT COUNT(*) AS remaining_tags FROM txn_tag WHERE txn_id = 990019; -- 0
COMMIT;

-- Edit then roll back an existing entry to prove its amount is restored.
START TRANSACTION;
UPDATE txn SET amount = 99.00 WHERE txn_id = 23 AND account_id = 1;
SELECT amount AS temporary_amount FROM txn WHERE txn_id = 23; -- 99.00
ROLLBACK;
SELECT amount AS restored_amount FROM txn WHERE txn_id = 23; -- 20.00

-- Examine February household 1 expenses using the account IDs in the seed.
SELECT txn_id, amount, txn_date, description
FROM txn
WHERE account_id IN (1, 21) AND txn_type = 'EXPENSE'
  AND txn_date BETWEEN '2026-02-01' AND '2026-02-28'
  AND description LIKE '%o%'
ORDER BY txn_date, txn_id
LIMIT 10;
