-- Run once in an empty Day 22 bank practice schema.
CREATE TABLE bank_account (
    account_id INT PRIMARY KEY,
    balance DECIMAL(12,2) NOT NULL,
    CONSTRAINT ck_bank_balance CHECK (balance >= 0)
) ENGINE=InnoDB;

INSERT INTO bank_account VALUES (1, 100.00), (2, 50.00);

START TRANSACTION;
UPDATE bank_account SET balance = balance - 30.00 WHERE account_id = 1;
UPDATE bank_account SET balance = balance + 30.00 WHERE account_id = 2;
COMMIT;

SELECT 'after commit' AS phase, account_id, balance
FROM bank_account ORDER BY account_id;

-- Force a CHECK failure on the credit-side statement after a successful debit.
-- Catch exactly that error, roll back, then let the script display stored balances.
DELIMITER //
CREATE PROCEDURE demonstrate_failed_transfer()
BEGIN
    DECLARE EXIT HANDLER FOR 3819
    BEGIN
        ROLLBACK;
        SELECT 'CHECK rejected second write; entire transfer rolled back' AS outcome;
    END;
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;
    UPDATE bank_account SET balance = balance - 20.00 WHERE account_id = 1;
    UPDATE bank_account SET balance = -1.00 WHERE account_id = 2;
    ROLLBACK;
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Expected the balance CHECK to fail';
END//
DELIMITER ;

CALL demonstrate_failed_transfer();

SELECT 'after forced rollback' AS phase, account_id, balance
FROM bank_account ORDER BY account_id;

START TRANSACTION;
UPDATE bank_account SET balance = balance - 10.00 WHERE account_id = 1;
UPDATE bank_account SET balance = balance + 10.00 WHERE account_id = 2;
SAVEPOINT after_transfer;
UPDATE bank_account SET balance = balance + 5.00 WHERE account_id = 2;
ROLLBACK TO SAVEPOINT after_transfer;
SELECT 'after savepoint rollback' AS phase, account_id, balance
FROM bank_account ORDER BY account_id;
ROLLBACK;

-- Each concurrency experiment starts on its own account at 100.00.
INSERT INTO bank_account VALUES (3, 100.00), (4, 100.00);
