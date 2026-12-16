# Day 27 — REST Design Principles

The [local workbook](<../../Project-Docs/PROJECT LIST & RUBRICS (2).xlsx>) covers REST in TOC row 46. Daily Plan row 28 gives the following exercise.

- **Daily hands-on task** — “API Design Review: design the REST API for a “school library” on paper (resources, URLs, methods, status codes); then critique 10 badly designed endpoints (e.g. GET /deleteBook?id=5) and fix them.”
- **Deliverable** — “API design table”
- **Done when** — “Every endpoint follows naming & status-code rules”

**Source limitation.** The workbook supplies one example, `GET /deleteBook?id=5`. The repository, workbook sheets and three PDFs in Project-Docs yielded no separate ten-item handout. The college library sample routes in Project Catalog belong to a different exercise. Only W1 below comes from the workbook. P1–P9 are original practice examples for this review. The full trainer list remains unverified.

## School library API design

This is a paper design. All paths below include the version prefix. As a simplifying design choice, each book ID represents one lendable copy. A loan links a member to a book. A null return date means the loan is active. Allow only one active loan per copy and keep returned loans for history. A book with loan history cannot be deleted in this design.

| ID | Method and URL | Request | Success response |
| --- | --- | --- | --- |
| A1 | `GET /api/v1/books?q=matilda&page=1` | Optional title search and one-based page number. No body. | 200 with a JSON array of books, including `[]` for no matches |
| A2 | `GET /api/v1/books/5` | Book ID in path. No body. | 200 with book 5 |
| A3 | `POST /api/v1/books` | JSON with title and author | 201 with created book and `Location: /api/v1/books/5` |
| A4 | `PUT /api/v1/books/5` | All editable fields, title and author | 200 with replaced book |
| A5 | `PATCH /api/v1/books/5` | JSON Merge Patch with changed fields only | 200 with updated book |
| A6 | `DELETE /api/v1/books/5` | Book ID in path. No body. | 204 with no body |
| A7 | `GET /api/v1/members/12` | Member ID in path. No body. | 200 with member ID and display name |
| A8 | `POST /api/v1/loans` | JSON with bookId and memberId | 201 with created loan and `Location: /api/v1/loans/81` |
| A9 | `GET /api/v1/loans?memberId=12&active=true` | Optional member and active filters. No body. | 200 with a JSON array of matching loans |
| A10 | `PATCH /api/v1/loans/81` | JSON Merge Patch with returnedOn | 200 with the returned loan |

The examples are independent. For instance, A6 assumes a book without loan history. For a single loan, `GET /api/v1/loans/81` reads the resource identified by A8's Location and returns 200 with the loan or 404 if absent.

## Original versus corrected endpoints

### Workbook example

| Source | Original | Problem | Correct method and URL | Success | Why the correction works |
| --- | --- | --- | --- | --- | --- |
| W1 | `GET /deleteBook?id=5` | A safe read triggers deletion. A crawler could follow this link. | `DELETE /api/v1/books/5` | 204 | DELETE expresses removal. The path identifies the book. No response body is needed. |

### Practice critiques only — no trainer attribution

| ID | Illustrative flawed design | Problem | Correct method and URL | Success | Why the correction works |
| --- | --- | --- | --- | --- | --- |
| P1 | `POST /searchBooks/matilda/1` | Uses a write-style request for a simple search and fixes filters into the path. | `GET /api/v1/books?q=matilda&page=1` | 200 | GET reads the collection. Optional filters can change independently. |
| P2 | `GET /getBook?id=5` | Repeats the method in the name and hides the item identity in a filter. | `GET /api/v1/books/5` | 200 | The same item URL supports reading, editing and deleting. |
| P3 | `GET /addBook?title=Matilda&author=Dahl` | A read creates a record and puts its fields in the URL. | `POST /api/v1/books` | 201 | Submit JSON to the collection. Location identifies the server-assigned ID. |
| P4 | `POST /replaceBook/5` | The action name obscures full replacement and retry behavior. | `PUT /api/v1/books/5` | 200 | Send all editable fields to the known item. Repeating the replacement leaves the same state. |
| P5 | `PUT /books/5/changeTitle` | A title-only change is presented as replacement. | `PATCH /api/v1/books/5` | 200 | Send only the title and retain the author. |
| P6 | `GET /MemberDetails/12` | Inconsistent casing and a view-specific name obscure the member resource. | `GET /api/v1/members/12` | 200 | A lowercase plural collection plus ID names one member. |
| P7 | `GET /issueBook?bookId=5&memberId=12` | A read changes availability and creates a borrowing record. | `POST /api/v1/loans` | 201 | A loan has its own ID, dates and lifecycle. Return its Location. |
| P8 | `GET /members/12/getActiveLoans` | Embeds a filter and action in a special route. | `GET /api/v1/loans?memberId=12&active=true` | 200 | Reuse the loans collection for different members and loan states. |
| P9 | `DELETE /loans/81` for a return | Removing the loan loses borrowing history. | `PATCH /api/v1/loans/81` | 200 | Set the return date on the existing loan and retain its history. |

## Walk through a checkout and return

These are proposed HTTP messages. No server is running. For A8, POST requests a new loan using IDs in a JSON body.

```http
POST /api/v1/loans HTTP/1.1
Host: library.example
Content-Type: application/json

{"bookId":5,"memberId":12}
```

```http
HTTP/1.1 201 Created
Location: /api/v1/loans/81
Content-Type: application/json

{"id":81,"bookId":5,"memberId":12,"returnedOn":null}
```

A second checkout of book 5 while this loan is active returns 409 with `{"error":"Book already on loan"}`. To return it, update the loan using A10.

```http
PATCH /api/v1/loans/81 HTTP/1.1
Host: library.example
Content-Type: application/merge-patch+json

{"returnedOn":"2026-12-17"}
```

```http
HTTP/1.1 200 OK
Content-Type: application/json

{"id":81,"bookId":5,"memberId":12,"returnedOn":"2026-12-17"}
```

Afterward, A9 excludes loan 81. For the book itself, A3 and A4 take `{"title":"Matilda","author":"Roald Dahl"}`. A5 can send just `{"title":"Matilda (Illustrated)"}`. The response includes the ID, changed title and unchanged author.

## Design checks

- **Naming and scope.** Use lowercase plural nouns. In `/books/{bookId}`, 5 replaces the path variable. Query parameters narrow a collection. A nested path such as `/members/12/loans` could express ownership, but A9 keeps one searchable collection.
- **Safety and retries.** GET is safe and idempotent. PUT and DELETE are idempotent in effect. A repeated DELETE can return 404 after a 204 because the book is already absent. POST and PATCH have no general idempotency guarantee. Setting the same return date can be handled idempotently.
- **Statelessness.** Each request carries the identifiers, inputs and any required credentials. The server can store loans without remembering a client's previous page or selected member.
- **Links.** A response could include links to the book and member so clients can discover related resources. This illustrates HATEOAS. The examples keep the payloads minimal.

| Error | Proposed use |
| --- | --- |
| 400 Bad Request | Malformed JSON or an invalid page parameter |
| 401 Unauthorized | Missing or invalid credentials on a protected operation, with a WWW-Authenticate challenge |
| 403 Forbidden | An authenticated member lacks permission to delete books |
| 404 Not Found | The requested book, member or loan does not exist |
| 409 Conflict | A copy is already on loan or deletion conflicts with loan history |
| 422 Unprocessable Content | Valid JSON with a blank title or a return date before checkout |
| 500 Internal Server Error | Unexpected server failure. Omit stack traces from responses. |

## Verification

PowerShell compared the two sets of rows. All 10 distinct method, URL and success-code combinations matched one-to-one, covering GET, POST, PUT, PATCH and DELETE. All seven JSON objects parsed with `ConvertFrom-Json`. These checks establish internal consistency only.

Review the tables in the Markdown preview. Compare W1 and P1–P9 against A1–A10 by method, URL and success code. Check that creation returns 201 and Location, deletion returns 204 without a body, and searches with no matches return 200 with an empty array.

This is a documentation exercise. Maven builds, curl calls and live HTTP tests do not apply. The supplied example is the only correction traceable to the workbook. A trainer handout is needed to verify the full set.
