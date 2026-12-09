-- Day 19 baseline. Select a new, empty MySQL schema before running.
-- Day 21 adds the business CHECK constraints, indexes and reporting view.
CREATE TABLE app_user (
    user_id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(254) NOT NULL,
    display_name VARCHAR(100) NOT NULL,
    UNIQUE KEY uq_user_email (email)
) ENGINE=InnoDB;

CREATE TABLE household (
    household_id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    display_name VARCHAR(100) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE household_member (
    household_id INT NOT NULL,
    user_id INT NOT NULL,
    member_role VARCHAR(12) NOT NULL,
    invitation_status VARCHAR(12) NOT NULL DEFAULT 'INVITED',
    PRIMARY KEY (household_id, user_id),
    CONSTRAINT fk_member_household FOREIGN KEY (household_id) REFERENCES household (household_id) ON DELETE CASCADE,
    CONSTRAINT fk_member_user FOREIGN KEY (user_id) REFERENCES app_user (user_id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE account (
    account_id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    household_id INT NOT NULL,
    account_name VARCHAR(100) NOT NULL,
    account_type VARCHAR(8) NOT NULL,
    opening_balance DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    CONSTRAINT fk_account_household FOREIGN KEY (household_id) REFERENCES household (household_id) ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE category (
    category_id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    category_key VARCHAR(80) NOT NULL,
    UNIQUE KEY uq_category_key (category_key)
) ENGINE=InnoDB;

CREATE TABLE tag (
    tag_id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    household_id INT NOT NULL,
    tag_name VARCHAR(80) NOT NULL,
    UNIQUE KEY uq_household_tag (household_id, tag_name),
    CONSTRAINT fk_tag_household FOREIGN KEY (household_id) REFERENCES household (household_id) ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE recurring_rule (
    recurring_rule_id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    account_id INT NOT NULL,
    category_id INT NOT NULL,
    txn_type VARCHAR(8) NOT NULL,
    amount DECIMAL(12,2) NOT NULL,
    first_due_date DATE NOT NULL,
    day_of_month INT NOT NULL,
    description VARCHAR(255) NOT NULL,
    CONSTRAINT fk_rule_account FOREIGN KEY (account_id) REFERENCES account (account_id) ON DELETE RESTRICT,
    CONSTRAINT fk_rule_category FOREIGN KEY (category_id) REFERENCES category (category_id) ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE txn (
    txn_id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    account_id INT NOT NULL,
    category_id INT NOT NULL,
    recurring_rule_id INT NULL,
    txn_type VARCHAR(8) NOT NULL,
    amount DECIMAL(12,2) NOT NULL,
    txn_date DATE NOT NULL,
    description VARCHAR(255) NOT NULL DEFAULT '',
    scheduled_occurrence_date DATE NULL,
    UNIQUE KEY uq_rule_occurrence (recurring_rule_id, scheduled_occurrence_date),
    CONSTRAINT fk_txn_account FOREIGN KEY (account_id) REFERENCES account (account_id) ON DELETE RESTRICT,
    CONSTRAINT fk_txn_category FOREIGN KEY (category_id) REFERENCES category (category_id) ON DELETE RESTRICT,
    CONSTRAINT fk_txn_rule FOREIGN KEY (recurring_rule_id) REFERENCES recurring_rule (recurring_rule_id) ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE txn_tag (
    txn_id INT NOT NULL,
    tag_id INT NOT NULL,
    PRIMARY KEY (txn_id, tag_id),
    CONSTRAINT fk_txn_tag_txn FOREIGN KEY (txn_id) REFERENCES txn (txn_id) ON DELETE CASCADE,
    CONSTRAINT fk_txn_tag_tag FOREIGN KEY (tag_id) REFERENCES tag (tag_id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE budget (
    budget_id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    household_id INT NOT NULL,
    category_id INT NOT NULL,
    budget_month DATE NOT NULL,
    limit_amount DECIMAL(12,2) NOT NULL,
    UNIQUE KEY uq_budget_scope (household_id, category_id, budget_month),
    CONSTRAINT fk_budget_household FOREIGN KEY (household_id) REFERENCES household (household_id) ON DELETE RESTRICT,
    CONSTRAINT fk_budget_category FOREIGN KEY (category_id) REFERENCES category (category_id) ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE alert (
    budget_id INT NOT NULL,
    threshold_percent INT NOT NULL,
    first_triggered_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (budget_id, threshold_percent),
    CONSTRAINT fk_alert_budget FOREIGN KEY (budget_id) REFERENCES budget (budget_id) ON DELETE CASCADE
) ENGINE=InnoDB;
