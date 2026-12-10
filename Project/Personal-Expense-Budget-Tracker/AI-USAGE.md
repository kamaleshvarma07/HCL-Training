# PEBT AI usage

## Day 23 — Stream and SQL review

The [Day 23 prompt](../../Daily-Tasks/Day-23/Prompts.md) specifies four provisional PEBT approaches to test. The Copilot CLI reported missing authentication. These review candidates and corrections were prepared with Codex. Each rejection below was reproduced by running the candidate against a known fixture. Production code and database structure were reused for the fixes.

| ID | AI candidate and observed failure | Decision and verified correction |
| --- | --- | --- |
| P1 · Stream | Group February expenses with `summingDouble(t -> t.getAmount().doubleValue())`. Adding 0.10 and 0.20 yielded 0.30000000000000004. | **Rejected.** Keep the grouping and reduce with `BigDecimal::add` as in `SpendingInsights.categoryTotals`. The fixture yielded exactly 0.30. |
| P2 · Stream | Collect February expenses with `toMap(getCategory, getAmount)` and no merge. Two groceries rows raised `IllegalStateException`. | **Rejected.** Group by canonical category and reduce each group. Filter the requested month and expense type. The existing method returned one groceries key at 1.30 across repeated and case/space variants. Income and the March boundary row were excluded. |
| P3 · SQL | Filter ledger month and expense type in WHERE after a LEFT JOIN. The aggregate returned two budget rows and omitted utilities. | **Rejected.** Use the existing `v_budget_status` view, which applies the ledger filters in ON and coalesces no matches to 0.00. Household 1 returned three rows, including utilities at 0.00. |
| P4 · SQL | Join `txn_tag` and sum at the resulting grain. The two-tag expense added an extra 20.00, giving transport 140.00. | **Rejected.** Reuse the one-row-per-transaction join from `reports.sql` R01. The two expected rows were groceries 25.00 and transport 120.00. |

The reviewed streams do not mutate the ledger. The SQL candidates and corrections are SELECT-only and limit results to the fixed fixture household. A future client needs to authorize access to the requested household before running those reports. The MySQL run and Java fixture serve separate entry points.

[Executable stream comparisons](../../Daily-Tasks/Day-23/PebtStreamCheck.java) · [Executable SQL comparisons](../../Daily-Tasks/Day-23/pebt-review.sql) · [Actual verification output](../../Daily-Tasks/Day-23/Verification-Output.txt)
