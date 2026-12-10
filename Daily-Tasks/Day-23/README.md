# Day 23 — AI Integration (Modern Java + SQL)

The updated workbook assigns this exercise in **Daily Plan**, row 24. The topic covers generating Java Streams and SQL with Copilot, reviewing functional code for side effects, incorrect collectors and readability, and testing joins and aggregates against known row counts. The named SQL review topics include join type, GROUP BY columns, and WHERE versus HAVING. [Official workbook](<../../Project-Docs/PROJECT LIST & RUBRICS (2).xlsx>)

- **Daily hands-on task** — “Ask Copilot for 3 stream pipelines and 3 SQL reports from written requirements; verify each with a test dataset of known answers; log errors and corrected versions.”
- **PEBT task** — “Log ≥ 2 AI stream and ≥ 2 AI SQL corrections in AI-USAGE.md for your project.”
- **Deliverable** — “AI validation log”
- **Done when** — “Every AI output verified against known results”
- **Git commit** — `day-23: ai-integration-modern-java`

## Generation and review log

GitHub Copilot Chat generated six Daily Task solutions from the [written requirements](Prompts.md). The [Copilot validation log](Copilot-Validation.md) preserves the six original snippets, their execution results, and the Java fixture compatibility correction. SQL 3 excludes paid orders with no lines, as D6 requires.

The executable files linked below are the earlier **Codex-generated examples**. The table summarizes their expected results. The four separately verified PEBT corrections also came from Codex. [PEBT AI usage log](../../Project/Personal-Expense-Budget-Tracker/AI-USAGE.md)

| ID | Requirement and review decision | Known result verified |
| --- | --- | --- |
| D1 | **Accepted.** Filter paid orders before grouping by buyer. Reduce with BigDecimal to avoid binary rounding and keep the stream free of external mutation. | Ada 0.30, Ben 10.00, Drew 10.01 |
| D2 | **Accepted.** Filter before mapping to buyer, deduplicate, then sort. | Ada, Ben, Drew |
| D3 | **Accepted.** Partition by paid status with counting. Both boolean keys exist even when a group or the entire input is empty. | Five paid, two unpaid, plus explicit zero-count cases |
| D4 | **Accepted.** LEFT JOIN from customer with the paid filter in ON. Group by both customer columns and coalesce the sum to zero. | Five rows. Cy and Eve show 0.00 |
| D5 | **Accepted.** Use WHERE for paid rows and HAVING for the strict aggregate threshold. | Drew (ID 4) qualifies at 10.01 from two smaller orders. Exactly 10.00 is excluded |
| D6 | **Accepted.** Preserve customers with LEFT JOIN and count distinct matching line order IDs. A paid order with no lines is excluded by the count. | Five rows. Ada, Ben and Drew each have one qualifying order |

The report statements are read-only. The setup uses session-local synthetic tables. The PEBT experiments use a separate freshly seeded schema and fixed household scope, with no interpolated user input. These checks exercise SQL report behavior and Java in-memory behavior separately.

## Reproduce the checks

Use JDK 21, PowerShell, and a practice MySQL 8 instance. From the repository root, use a login path whose account can create schemas. Omit `-LoginPath` and pass `-User` only for a local isolated instance that accepts that user without a password.

```powershell
& ./Daily-Tasks/Day-23/Verify-Day23.ps1 -Mysql 'C:/Program Files/MySQL/MySQL Server 8.0/bin/mysql.exe' -LoginPath training -Port 3306
```

The verifier creates uniquely named practice schemas and prints their names. It stops on a MySQL error, a changed result row, or a Java assertion failure. It leaves the new schemas available for inspection. No existing schema is reset or dropped.

[Daily Java pipelines](StreamPipelineCheck.java) · [Daily SQL reports](reports.sql) · [PEBT Java check](PebtStreamCheck.java) · [PEBT SQL review](pebt-review.sql) · [Observed verification output](Verification-Output.txt)
