# Day 35 requirements checklist

Source: PROJECT LIST & RUBRICS (2).xlsx, Daily Plan row 36, week 6,
sprint 3, module 6. Topic: Project Build Day - Service 1.

The following technical checks apply to the approved standalone exercise.
They are not a reconstruction of the missing Concept Mandate.

| Scope | Status | Evidence or outstanding action |
| --- | --- | --- |
| Layer review | AI-assisted | [Review findings](REVIEW.md) |
| Exchange repositories and review each partner's service | PENDING | Requires partner repository, review scope and actual comments from both sides. |
| Concept Mandate rows 5 and 6 | UNAVAILABLE | Obtain the authoritative rows and map each item to evidence. |
| Official Done When: Service 1 meets those rows | UNVERIFIED | No sign-off without the source checklist and verification. |
| Complete the first domain service in the assigned project | OUT OF SCOPE | This standalone Books service does not establish PEBT completion. |
| PR with review comments resolved | PENDING | [Draft only](PR.md). Requires a real PR, reviewer feedback, fixes and resolution evidence. |

## Source search

The workbook's nine sheets contain two references to Concept Mandate in
Daily Plan and no checklist under that name. The Mandatory NFR sheet is a
different document. The search covered project and daily task Markdown and
the extracted text of all three Project-Docs PDFs (assignment, coding
assessment and Modules 2-5 lecture materials). No matching mandate was found.
Text extraction cannot exclude an image-only checklist. No criteria were
inferred from the numbering of another table.

## Verified standalone work

| Check | Status | Evidence |
| --- | --- | --- |
| REST CRUD, partial update and author lookup | VERIFIED | test-api.cjs and test-review.cjs |
| DTO constraints, ISBN and structured errors | VERIFIED | test-api.cjs and size error check |
| JPA, migrations and paging | VERIFIED | MySQL V1/V2 success and BooksTest |
| Swagger UI resources and OpenAPI | VERIFIED | test-review.cjs checks all nine operations via HTTP |
| Transaction rollback and version conflict | VERIFIED | BooksTest and test-loans.cjs |
| Build, review log and PR draft | VERIFIED | [Run evidence](REVIEW.md) and [PR draft](PR.md) |
