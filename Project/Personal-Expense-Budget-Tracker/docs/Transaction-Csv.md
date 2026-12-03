# Transaction CSV import

Option 7 reads a UTF-8 file. The exact header is `accountId,type,category,amount,date,description`. An initial UTF-8 BOM is accepted. Use an existing account ID, INCOME or EXPENSE, a nonblank category, a positive decimal amount, an ISO date such as 2026-02-01, and an optional description. Fields may be quoted. A literal quote inside a quoted field is written as two quotes. Every record occupies one physical line. Blank lines and embedded line breaks are rejected. Use [sample-transactions.csv](sample-transactions.csv) in a fresh session with the seeded account.

The importer reads and checks the file before publishing any changes. It checks account, type, amount, and available funds against a candidate ledger in row order. Rejection reports row numbers and leaves committed transactions, account balances, the pending queue, and IDs intact. Accepted rows are appended to the committed ledger. Existing queued items remain pending and will be evaluated against that ledger when processed.

Option 8 shows income and expense totals for months with activity and per-month expense splits. Bars compare expenses against the highest month or a category against its month's total. Calculations use BigDecimal and rounding applies only to display widths and percentages.
