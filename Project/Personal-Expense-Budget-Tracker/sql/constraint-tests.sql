-- Expected-failure inserts. Run individually or use Day 21's Verify-Sql.ps1.

-- EXPECT 1062 app_user_pk
INSERT INTO app_user (user_id, email, display_name) VALUES (1, 'invalid-case@example.test', 'Practice User');

-- EXPECT 1048 app_user_email_required
INSERT INTO app_user (user_id, email, display_name) VALUES (990021, NULL, 'Practice User');

-- EXPECT 1048 app_user_display_name_required
INSERT INTO app_user (user_id, email, display_name) VALUES (990021, 'invalid-case@example.test', NULL);

-- EXPECT 3819 ck_user_email
INSERT INTO app_user (user_id, email, display_name) VALUES (990021, 'UPPER@example.test', 'Practice User');

-- EXPECT 3819 ck_user_name
INSERT INTO app_user (user_id, email, display_name) VALUES (990021, 'invalid-case@example.test', '');

-- EXPECT 1062 uq_user_email
INSERT INTO app_user (user_id, email, display_name) VALUES (990021, 'member1@example.test', 'Practice User');

-- EXPECT 1062 household_pk
INSERT INTO household (household_id, display_name) VALUES (1, 'Practice household');

-- EXPECT 1048 household_display_name_required
INSERT INTO household (household_id, display_name) VALUES (990021, NULL);

-- EXPECT 3819 ck_household_name
INSERT INTO household (household_id, display_name) VALUES (990021, '');

-- EXPECT 1062 household_member_pk
INSERT INTO household_member (household_id, user_id, member_role, invitation_status) VALUES (1, 1, 'MEMBER', 'ACTIVE');

-- EXPECT 1048 household_member_household_id_required
INSERT INTO household_member (household_id, user_id, member_role, invitation_status) VALUES (NULL, 1, 'MEMBER', 'ACTIVE');

-- EXPECT 1048 household_member_user_id_required
INSERT INTO household_member (household_id, user_id, member_role, invitation_status) VALUES (2, NULL, 'MEMBER', 'ACTIVE');

-- EXPECT 1048 household_member_member_role_required
INSERT INTO household_member (household_id, user_id, member_role, invitation_status) VALUES (2, 1, NULL, 'ACTIVE');

-- EXPECT 1048 household_member_invitation_status_required
INSERT INTO household_member (household_id, user_id, member_role, invitation_status) VALUES (2, 1, 'MEMBER', NULL);

-- EXPECT 1452 fk_member_household
INSERT INTO household_member (household_id, user_id, member_role, invitation_status) VALUES (880021, 1, 'MEMBER', 'ACTIVE');

-- EXPECT 1452 fk_member_user
INSERT INTO household_member (household_id, user_id, member_role, invitation_status) VALUES (2, 880021, 'MEMBER', 'ACTIVE');

-- EXPECT 3819 ck_member_role
INSERT INTO household_member (household_id, user_id, member_role, invitation_status) VALUES (2, 1, 'INVALID', 'ACTIVE');

-- EXPECT 3819 ck_invitation
INSERT INTO household_member (household_id, user_id, member_role, invitation_status) VALUES (2, 1, 'MEMBER', 'INVALID');

-- EXPECT 1062 account_pk
INSERT INTO account (account_id, household_id, account_name, account_type, opening_balance) VALUES (1, 1, 'Practice wallet', 'CASH', 0);

-- EXPECT 1048 account_household_id_required
INSERT INTO account (account_id, household_id, account_name, account_type, opening_balance) VALUES (990021, NULL, 'Practice wallet', 'CASH', 0);

-- EXPECT 1048 account_account_name_required
INSERT INTO account (account_id, household_id, account_name, account_type, opening_balance) VALUES (990021, 1, NULL, 'CASH', 0);

-- EXPECT 1048 account_account_type_required
INSERT INTO account (account_id, household_id, account_name, account_type, opening_balance) VALUES (990021, 1, 'Practice wallet', NULL, 0);

-- EXPECT 1048 account_opening_balance_required
INSERT INTO account (account_id, household_id, account_name, account_type, opening_balance) VALUES (990021, 1, 'Practice wallet', 'CASH', NULL);

-- EXPECT 1452 fk_account_household
INSERT INTO account (account_id, household_id, account_name, account_type, opening_balance) VALUES (990021, 880021, 'Practice wallet', 'CASH', 0);

-- EXPECT 3819 ck_account_name
INSERT INTO account (account_id, household_id, account_name, account_type, opening_balance) VALUES (990021, 1, '', 'CASH', 0);

-- EXPECT 3819 ck_account_type
INSERT INTO account (account_id, household_id, account_name, account_type, opening_balance) VALUES (990021, 1, 'Practice wallet', 'INVALID', 0);

-- EXPECT 3819 ck_opening_balance
INSERT INTO account (account_id, household_id, account_name, account_type, opening_balance) VALUES (990021, 1, 'Practice wallet', 'CASH', -1);

-- EXPECT 1062 category_pk
INSERT INTO category (category_id, category_key) VALUES (1, 'practice-category');

-- EXPECT 1048 category_category_key_required
INSERT INTO category (category_id, category_key) VALUES (990021, NULL);

-- EXPECT 3819 ck_category_key
INSERT INTO category (category_id, category_key) VALUES (990021, 'UPPER');

-- EXPECT 1062 uq_category_key
INSERT INTO category (category_id, category_key) VALUES (990021, 'groceries');

-- EXPECT 1062 tag_pk
INSERT INTO tag (tag_id, household_id, tag_name) VALUES (1, 1, 'practice-tag');

-- EXPECT 1048 tag_household_id_required
INSERT INTO tag (tag_id, household_id, tag_name) VALUES (990021, NULL, 'practice-tag');

-- EXPECT 1048 tag_tag_name_required
INSERT INTO tag (tag_id, household_id, tag_name) VALUES (990021, 1, NULL);

-- EXPECT 1452 fk_tag_household
INSERT INTO tag (tag_id, household_id, tag_name) VALUES (990021, 880021, 'practice-tag');

-- EXPECT 3819 ck_tag_name
INSERT INTO tag (tag_id, household_id, tag_name) VALUES (990021, 1, '');

-- EXPECT 1062 uq_household_tag
INSERT INTO tag (tag_id, household_id, tag_name) VALUES (990021, 1, 'monthly');

-- EXPECT 1062 recurring_rule_pk
INSERT INTO recurring_rule (recurring_rule_id, account_id, category_id, txn_type, amount, first_due_date, day_of_month, description) VALUES (1, 1, 1, 'EXPENSE', 1, '2026-02-01', 1, 'Practice rule');

-- EXPECT 1048 recurring_rule_account_id_required
INSERT INTO recurring_rule (recurring_rule_id, account_id, category_id, txn_type, amount, first_due_date, day_of_month, description) VALUES (990021, NULL, 1, 'EXPENSE', 1, '2026-02-01', 1, 'Practice rule');

-- EXPECT 1048 recurring_rule_category_id_required
INSERT INTO recurring_rule (recurring_rule_id, account_id, category_id, txn_type, amount, first_due_date, day_of_month, description) VALUES (990021, 1, NULL, 'EXPENSE', 1, '2026-02-01', 1, 'Practice rule');

-- EXPECT 1048 recurring_rule_txn_type_required
INSERT INTO recurring_rule (recurring_rule_id, account_id, category_id, txn_type, amount, first_due_date, day_of_month, description) VALUES (990021, 1, 1, NULL, 1, '2026-02-01', 1, 'Practice rule');

-- EXPECT 1048 recurring_rule_amount_required
INSERT INTO recurring_rule (recurring_rule_id, account_id, category_id, txn_type, amount, first_due_date, day_of_month, description) VALUES (990021, 1, 1, 'EXPENSE', NULL, '2026-02-01', 1, 'Practice rule');

-- EXPECT 1048 recurring_rule_first_due_date_required
INSERT INTO recurring_rule (recurring_rule_id, account_id, category_id, txn_type, amount, first_due_date, day_of_month, description) VALUES (990021, 1, 1, 'EXPENSE', 1, NULL, 1, 'Practice rule');

-- EXPECT 1048 recurring_rule_day_of_month_required
INSERT INTO recurring_rule (recurring_rule_id, account_id, category_id, txn_type, amount, first_due_date, day_of_month, description) VALUES (990021, 1, 1, 'EXPENSE', 1, '2026-02-01', NULL, 'Practice rule');

-- EXPECT 1048 recurring_rule_description_required
INSERT INTO recurring_rule (recurring_rule_id, account_id, category_id, txn_type, amount, first_due_date, day_of_month, description) VALUES (990021, 1, 1, 'EXPENSE', 1, '2026-02-01', 1, NULL);

-- EXPECT 1452 fk_rule_account
INSERT INTO recurring_rule (recurring_rule_id, account_id, category_id, txn_type, amount, first_due_date, day_of_month, description) VALUES (990021, 880021, 1, 'EXPENSE', 1, '2026-02-01', 1, 'Practice rule');

-- EXPECT 1452 fk_rule_category
INSERT INTO recurring_rule (recurring_rule_id, account_id, category_id, txn_type, amount, first_due_date, day_of_month, description) VALUES (990021, 1, 880021, 'EXPENSE', 1, '2026-02-01', 1, 'Practice rule');

-- EXPECT 3819 ck_rule_type
INSERT INTO recurring_rule (recurring_rule_id, account_id, category_id, txn_type, amount, first_due_date, day_of_month, description) VALUES (990021, 1, 1, 'INVALID', 1, '2026-02-01', 1, 'Practice rule');

-- EXPECT 3819 ck_rule_amount
INSERT INTO recurring_rule (recurring_rule_id, account_id, category_id, txn_type, amount, first_due_date, day_of_month, description) VALUES (990021, 1, 1, 'EXPENSE', 0, '2026-02-01', 1, 'Practice rule');

-- EXPECT 3819 ck_rule_day
INSERT INTO recurring_rule (recurring_rule_id, account_id, category_id, txn_type, amount, first_due_date, day_of_month, description) VALUES (990021, 1, 1, 'EXPENSE', 1, '2026-02-01', 32, 'Practice rule');

-- EXPECT 3819 ck_rule_description
INSERT INTO recurring_rule (recurring_rule_id, account_id, category_id, txn_type, amount, first_due_date, day_of_month, description) VALUES (990021, 1, 1, 'EXPENSE', 1, '2026-02-01', 1, '');

-- EXPECT 1062 txn_pk
INSERT INTO txn (txn_id, account_id, category_id, recurring_rule_id, txn_type, amount, txn_date, description, scheduled_occurrence_date) VALUES (1, 1, 1, NULL, 'EXPENSE', 1, '2026-02-01', 'Practice transaction', NULL);

-- EXPECT 1048 txn_account_id_required
INSERT INTO txn (txn_id, account_id, category_id, recurring_rule_id, txn_type, amount, txn_date, description, scheduled_occurrence_date) VALUES (990021, NULL, 1, NULL, 'EXPENSE', 1, '2026-02-01', 'Practice transaction', NULL);

-- EXPECT 1048 txn_category_id_required
INSERT INTO txn (txn_id, account_id, category_id, recurring_rule_id, txn_type, amount, txn_date, description, scheduled_occurrence_date) VALUES (990021, 1, NULL, NULL, 'EXPENSE', 1, '2026-02-01', 'Practice transaction', NULL);

-- EXPECT 1048 txn_txn_type_required
INSERT INTO txn (txn_id, account_id, category_id, recurring_rule_id, txn_type, amount, txn_date, description, scheduled_occurrence_date) VALUES (990021, 1, 1, NULL, NULL, 1, '2026-02-01', 'Practice transaction', NULL);

-- EXPECT 1048 txn_amount_required
INSERT INTO txn (txn_id, account_id, category_id, recurring_rule_id, txn_type, amount, txn_date, description, scheduled_occurrence_date) VALUES (990021, 1, 1, NULL, 'EXPENSE', NULL, '2026-02-01', 'Practice transaction', NULL);

-- EXPECT 1048 txn_txn_date_required
INSERT INTO txn (txn_id, account_id, category_id, recurring_rule_id, txn_type, amount, txn_date, description, scheduled_occurrence_date) VALUES (990021, 1, 1, NULL, 'EXPENSE', 1, NULL, 'Practice transaction', NULL);

-- EXPECT 1048 txn_description_required
INSERT INTO txn (txn_id, account_id, category_id, recurring_rule_id, txn_type, amount, txn_date, description, scheduled_occurrence_date) VALUES (990021, 1, 1, NULL, 'EXPENSE', 1, '2026-02-01', NULL, NULL);

-- EXPECT 1452 fk_txn_account
INSERT INTO txn (txn_id, account_id, category_id, recurring_rule_id, txn_type, amount, txn_date, description, scheduled_occurrence_date) VALUES (990021, 880021, 1, NULL, 'EXPENSE', 1, '2026-02-01', 'Practice transaction', NULL);

-- EXPECT 1452 fk_txn_category
INSERT INTO txn (txn_id, account_id, category_id, recurring_rule_id, txn_type, amount, txn_date, description, scheduled_occurrence_date) VALUES (990021, 1, 880021, NULL, 'EXPENSE', 1, '2026-02-01', 'Practice transaction', NULL);

-- EXPECT 1452 fk_txn_rule
INSERT INTO txn (txn_id, account_id, category_id, recurring_rule_id, txn_type, amount, txn_date, description, scheduled_occurrence_date) VALUES (990021, 1, 1, 880021, 'EXPENSE', 1, '2026-02-01', 'Practice transaction', '2026-04-05');

-- EXPECT 3819 ck_txn_type
INSERT INTO txn (txn_id, account_id, category_id, recurring_rule_id, txn_type, amount, txn_date, description, scheduled_occurrence_date) VALUES (990021, 1, 1, NULL, 'INVALID', 1, '2026-02-01', 'Practice transaction', NULL);

-- EXPECT 3819 ck_txn_amount
INSERT INTO txn (txn_id, account_id, category_id, recurring_rule_id, txn_type, amount, txn_date, description, scheduled_occurrence_date) VALUES (990021, 1, 1, NULL, 'EXPENSE', 0, '2026-02-01', 'Practice transaction', NULL);

-- EXPECT 3819 ck_txn_occurrence
INSERT INTO txn (txn_id, account_id, category_id, recurring_rule_id, txn_type, amount, txn_date, description, scheduled_occurrence_date) VALUES (990021, 1, 1, NULL, 'EXPENSE', 1, '2026-02-01', 'Practice transaction', '2026-04-05');

-- EXPECT 1062 uq_rule_occurrence
INSERT INTO txn (txn_id, account_id, category_id, recurring_rule_id, txn_type, amount, txn_date, description, scheduled_occurrence_date) VALUES (990021, 1, 1, 1, 'EXPENSE', 1, '2026-02-01', 'Practice transaction', '2026-02-05');

-- EXPECT 3819 ck_txn_occurrence_missing_date
INSERT INTO txn (txn_id, account_id, category_id, recurring_rule_id, txn_type, amount, txn_date, description, scheduled_occurrence_date) VALUES (990021, 1, 1, 1, 'EXPENSE', 1, '2026-02-01', 'Practice transaction', NULL);

-- EXPECT 1062 txn_tag_pk
INSERT INTO txn_tag (txn_id, tag_id) VALUES (1, 1);

-- EXPECT 1048 txn_tag_txn_id_required
INSERT INTO txn_tag (txn_id, tag_id) VALUES (NULL, 1);

-- EXPECT 1048 txn_tag_tag_id_required
INSERT INTO txn_tag (txn_id, tag_id) VALUES (21, NULL);

-- EXPECT 1452 fk_txn_tag_txn
INSERT INTO txn_tag (txn_id, tag_id) VALUES (880021, 1);

-- EXPECT 1452 fk_txn_tag_tag
INSERT INTO txn_tag (txn_id, tag_id) VALUES (21, 880021);

-- EXPECT 1062 budget_pk
INSERT INTO budget (budget_id, household_id, category_id, budget_month, limit_amount) VALUES (1, 1, 1, '2026-05-01', 1);

-- EXPECT 1048 budget_household_id_required
INSERT INTO budget (budget_id, household_id, category_id, budget_month, limit_amount) VALUES (990021, NULL, 1, '2026-05-01', 1);

-- EXPECT 1048 budget_category_id_required
INSERT INTO budget (budget_id, household_id, category_id, budget_month, limit_amount) VALUES (990021, 1, NULL, '2026-05-01', 1);

-- EXPECT 1048 budget_budget_month_required
INSERT INTO budget (budget_id, household_id, category_id, budget_month, limit_amount) VALUES (990021, 1, 1, NULL, 1);

-- EXPECT 1048 budget_limit_amount_required
INSERT INTO budget (budget_id, household_id, category_id, budget_month, limit_amount) VALUES (990021, 1, 1, '2026-05-01', NULL);

-- EXPECT 1452 fk_budget_household
INSERT INTO budget (budget_id, household_id, category_id, budget_month, limit_amount) VALUES (990021, 880021, 1, '2026-05-01', 1);

-- EXPECT 1452 fk_budget_category
INSERT INTO budget (budget_id, household_id, category_id, budget_month, limit_amount) VALUES (990021, 1, 880021, '2026-05-01', 1);

-- EXPECT 3819 ck_budget_month
INSERT INTO budget (budget_id, household_id, category_id, budget_month, limit_amount) VALUES (990021, 1, 1, '2026-04-15', 1);

-- EXPECT 3819 ck_budget_limit
INSERT INTO budget (budget_id, household_id, category_id, budget_month, limit_amount) VALUES (990021, 1, 1, '2026-05-01', 0);

-- EXPECT 1062 uq_budget_scope
INSERT INTO budget (budget_id, household_id, category_id, budget_month, limit_amount) VALUES (990021, 1, 2, '2026-02-01', 1);

-- EXPECT 1062 alert_pk
INSERT INTO alert (budget_id, threshold_percent, first_triggered_at) VALUES (1, 80, '2026-02-05 12:00:00');

-- EXPECT 1048 alert_budget_id_required
INSERT INTO alert (budget_id, threshold_percent, first_triggered_at) VALUES (NULL, 80, '2026-02-05 12:00:00');

-- EXPECT 1048 alert_threshold_percent_required
INSERT INTO alert (budget_id, threshold_percent, first_triggered_at) VALUES (21, NULL, '2026-02-05 12:00:00');

-- EXPECT 1048 alert_first_triggered_at_required
INSERT INTO alert (budget_id, threshold_percent, first_triggered_at) VALUES (21, 80, NULL);

-- EXPECT 1452 fk_alert_budget
INSERT INTO alert (budget_id, threshold_percent, first_triggered_at) VALUES (880021, 80, '2026-02-05 12:00:00');

-- EXPECT 3819 ck_threshold
INSERT INTO alert (budget_id, threshold_percent, first_triggered_at) VALUES (21, 90, '2026-02-05 12:00:00');
