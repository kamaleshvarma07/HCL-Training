-- Apply once after schema.sql and constraints.sql in the selected PEBT schema.
-- CALL from a standalone session with autocommit enabled. This routine owns its transaction.
DELIMITER //
CREATE PROCEDURE post_tagged_expense(
    IN p_user_id INT,
    IN p_account_id INT,
    IN p_category_id INT,
    IN p_tag_id INT,
    IN p_amount DECIMAL(12,2),
    IN p_txn_date DATE,
    IN p_description VARCHAR(255)
)
BEGIN
    -- Set isolation for this transaction only. An existing transaction makes SET fail
    -- before the rollback handler is installed, preserving the caller's work.
    SET TRANSACTION ISOLATION LEVEL READ COMMITTED;

    BEGIN
        DECLARE v_household_id INT;
        DECLARE v_member_id INT;
        DECLARE v_tag_id INT;
        DECLARE v_opening_balance DECIMAL(12,2);
        DECLARE v_available DECIMAL(22,2);
        DECLARE v_txn_id INT;

        DECLARE EXIT HANDLER FOR SQLEXCEPTION
        BEGIN
            ROLLBACK;
            RESIGNAL;
        END;

        START TRANSACTION;
        IF p_amount IS NULL OR p_amount <= 0 THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Expense amount must be positive';
        END IF;

        -- Serialize ledger changes on the parent account row before reading its ledger.
        SELECT household_id, opening_balance INTO v_household_id, v_opening_balance
        FROM account WHERE account_id = p_account_id FOR UPDATE;

        SELECT user_id INTO v_member_id
        FROM household_member
        WHERE household_id = v_household_id AND user_id = p_user_id
          AND invitation_status = 'ACTIVE'
        FOR SHARE;

        IF v_member_id IS NULL THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Account unavailable for this member';
        END IF;

        SELECT v_opening_balance + COALESCE(SUM(
            CASE txn_type WHEN 'INCOME' THEN amount ELSE -amount END
        ), 0.00) INTO v_available
        FROM txn WHERE account_id = p_account_id;

        IF v_available < p_amount THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Insufficient funds';
        END IF;

        INSERT INTO txn (account_id, category_id, txn_type, amount, txn_date, description)
        VALUES (p_account_id, p_category_id, 'EXPENSE', p_amount, p_txn_date, p_description);
        SET v_txn_id = LAST_INSERT_ID();

        -- Validate the second write's scope. A rejection also undoes the new ledger row.
        SELECT tag_id INTO v_tag_id
        FROM tag WHERE tag_id = p_tag_id AND household_id = v_household_id
        FOR SHARE;

        IF v_tag_id IS NULL THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Tag unavailable for this household';
        END IF;

        INSERT INTO txn_tag (txn_id, tag_id) VALUES (v_txn_id, v_tag_id);
        COMMIT;

        SELECT v_txn_id AS txn_id, v_available - p_amount AS remaining_balance;
    END;
END//
DELIMITER ;
