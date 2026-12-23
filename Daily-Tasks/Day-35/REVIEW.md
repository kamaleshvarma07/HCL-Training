# AI-assisted service review

Scope: Day 33 Books API used as a read-only baseline for Day 35. Review
method: manual source inspection by Codex followed by executable checks.
These observations are independent of any human review. No partner has
reviewed this work through this session.

## Findings and changes

| Finding in baseline | Change in Day 35 | How to check |
| --- | --- | --- |
| BookController handled HTTP, queries, author reuse, PATCH merging and persistence in a controller-wide transaction. | BookService owns these rules. Its reads are read-only transactions. Its writes include author lookup and the book change together. | Follow create and patch from controller to service. Run test-api.cjs for successful and rejected writes. |
| DTOs were nested in the controller, so the XML writer depended on a web controller class. | BookDtos contains request and response records shared by the service, web layer and converter. | Check XML ISBN and JSON responses in test-api.cjs. |
| LoanController queried BookRepository directly for loan status. | BorrowService reads status and maps it to a record in a read-only transaction. | test-loans.cjs reads both records after a conflict. |
| An invalid page size produced an error for page. | Validate size separately and identify the failing field. | test-review.cjs checks size=0 returns 400 and errors[0].field equals size. |
| Loan errors appeared in prose without explicit response entries. | Declare success and error responses for loan creation in OpenAPI. | test-review.cjs checks 204, 400, 404 and 409 in the live document. |

## Review limits

The tests use an isolated database. They do not represent load testing.
The stale-version test uses a detached entity, not simultaneous HTTP clients.
The nested author list is still unpaged. A popular author could produce a
large response. Borrowing does not prevent deletion of a borrowed book.
Confirm the expected lifecycle with a reviewer before adding that policy.

## Run evidence

The first compile caught an omitted ApiResponse import during extraction.
After restoring it, Maven package built the executable JAR on Java 21.
Flyway recorded success for V1 and V2 on isolated MySQL 8.0.46.

- BooksTest passed 3/3 with zero skips. A full page used two statements
  and no secondary entity fetch. A flushed update rolled back after a later
  conflict. A stale version could not overwrite the committed loan.
- test-api.cjs passed 27/27 live requests against the JAR.
- test-loans.cjs passed 12/12. After HTTP 409, book 11 was available at
  version 0 and book 12 remained borrowed at version 1.
- test-review.cjs passed 9/9. The UI HTML, bundle and configuration loaded,
  and all nine operations appeared in the live specification. Browser
  interaction was not automated.

Use the [README](README.md) to repeat the run. Generated IDs can differ.
