# PEBT logical ER diagram

Source is JFS-20, Project Catalog row 23, Core DB Entities. The diagram covers all ten catalog entities and adds `household_member` to represent the invite-member feature. This design uses households as ownership scopes. A personal ledger uses a household with one member. A shared ledger grants access through active membership. This is a proposed database design for the existing console project.

```mermaid
erDiagram
    APP_USER ||--o{ HOUSEHOLD_MEMBER : joins_through
    HOUSEHOLD ||--o{ HOUSEHOLD_MEMBER : has
    HOUSEHOLD ||--o{ ACCOUNT : contains
    HOUSEHOLD ||--o{ BUDGET : sets
    HOUSEHOLD ||--o{ TAG : defines
    ACCOUNT ||--o{ TXN : records
    ACCOUNT ||--o{ RECURRING_RULE : schedules
    CATEGORY ||--o{ TXN : classifies
    CATEGORY ||--o{ RECURRING_RULE : classifies
    CATEGORY ||--o{ BUDGET : classifies
    RECURRING_RULE o|--o{ TXN : generates
    TXN ||--o{ TXN_TAG : has
    TAG ||--o{ TXN_TAG : labels
    BUDGET ||--o{ ALERT : triggers
```

`||` means exactly one, `o|` means zero or one, and `o{` means zero or many. For example, a transaction has exactly one account and may have one originating recurring rule. Each link row in either junction has exactly one parent on each side.

| Entity | Primary key | Foreign keys | Other data and key rules |
|---|---|---|---|
| app_user | user_id | — | Unique, required normalized email as alternate key, display name |
| household | household_id | — | Display name, which may repeat |
| household_member | (household_id, user_id) | household_id → household, user_id → app_user | Member role and invitation status for that user in that household |
| account | account_id | household_id → household | Name, account type, opening balance |
| category | category_id | — | Global category vocabulary with a unique normalized category key |
| txn | txn_id | account_id → account, category_id → category, recurring_rule_id → recurring_rule (optional) | Type, amount, transaction date, description, optional scheduled occurrence date. Generated rows have a unique (recurring_rule_id, scheduled_occurrence_date) pair |
| tag | tag_id | household_id → household | Normalized name, unique within household |
| txn_tag | (txn_id, tag_id) | txn_id → txn, tag_id → tag | One assignment for each transaction and tag pair |
| recurring_rule | recurring_rule_id | account_id → account, category_id → category | Type, amount, first due date, day of month, description |
| budget | budget_id | household_id → household, category_id → category | Month and limit. (household_id, category_id, budget_month) is an alternate key |
| alert | (budget_id, threshold_percent) | budget_id → budget | First triggered timestamp for the threshold. Allowed thresholds are 80 and 100 |

### Integrity and normal form

- Member roles and invitation statuses depend on both parts of the membership key. A transaction can have multiple tags and a tag can label multiple transactions. Each pair occurs once. A tag assignment must stay within the transaction account's household. This cross-table rule and active membership checks belong in future persistence and authorization work. A newly created household receives its initial member as part of creation.
- A recurring rule supplies defaults for a generated transaction. The transaction stores historical posted values and keeps its original occurrence key when its editable details change. A manual transaction has neither occurrence field. A generated transaction has both, and its rule must belong to an account in the same household. Using the scheduled date for uniqueness preserves the distinction between a scheduled occurrence and an edited posting date.
- Budget month is a single year-month value. There is one budget per category, month, and household. An alert models the first recorded event per budget and threshold. Current status is computed from spending and the limit, so removing or editing an expense can lower the current status.
- Monetary fields use exact decimals and map to Java `BigDecimal` and the mandatory `DECIMAL(12,2)` storage convention. Transaction and scheduled dates are calendar dates. Alert timestamps use UTC. Current balances, spending, and chart totals are derived from the ledger.
- Attributes are atomic. Junctions avoid collections inside rows and their facts depend on the entire composite key. Each relation stores facts under its own key. Category names, household names, and user details live in their respective relations, avoiding transitive dependencies in transactions, budgets, and membership. Monetary amounts on posted transactions are independent historical facts under the snapshot rule above.

The design supports FR1–FR3 with accounts and ledger entries, FR4 through recurring rules, FR5–FR6 through budgets and alerts, and FR7–FR8 using the transaction ledger. CSV validation remains an application concern. The ownership relationships support planning for NFR-P1, and exact money types address the logical design portion of NFR-P4 and Mandatory NFR-06.
