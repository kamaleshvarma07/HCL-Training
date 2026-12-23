# Day 30 - Validation & Error Handling

Daily Plan row 31 (week 5, sprint 3, module 6) extends the Day 29 Books API.
The goal is to reject invalid input with HTTP 400 and a ProblemDetail containing
field errors. The error samples below are the hands-on deliverable.

## How validation works

1. POST /books creates a book. PUT /books/{id} replaces one. Spring reads JSON
   into BookRequest and runs Bean Validation because of @Valid. @NotBlank
   requires title and author. This exercise uses @Size limits of 200 and 100
   characters respectively. The workbook does not specify those limits.
2. @ValidIsbn delegates to IsbnValidator. ISBN is optional for compatibility.
   Omit it or use null when unknown. Supply a string to preserve leading zeros.
   Spaces and hyphens can separate digits. ISBN-10 uses a weighted sum divisible
   by 11 and allows a final X. ISBN-13 starts with 978 or 979 and its alternating
   weighted sum must be divisible by 10. This checks format and checksum only.
3. PATCH /books/{id} merges supplied fields with the saved values. The controller
   validates the result before saving, so a bad update leaves the book unchanged.
   An explicit null clears ISBN but is invalid for title or author.
4. BookAdvice uses @RestControllerAdvice to turn exceptions into ProblemDetail
   responses (RFC 7807). The errors array identifies each field and explains
   what to fix. An unreadable JSON object gets a body error. A nonnumeric ID
   returns 400. A missing record returns 404.

Validation groups let applications select rules for different operations.
Here the same rules apply to every complete book. Other session constraints
include @Email for addresses, @Positive for numbers and @Future for dates.
The book DTO has no such fields.

## Build, run and test

Use JDK 21, Maven and Node.js 18+ in Daily-Tasks/Day-30. In PowerShell run

```powershell
mvn package
java -jar target/books-1.0.jar --server.address=127.0.0.1 --server.port=18230
```

After startup, run the HTTP tests in another terminal in this folder.

```powershell
node test-api.cjs
```

Expect `Passed requests: 27`. The script uses built-in Node modules and checks
18 invalid requests for 400, the problem media type and the expected fields.
It also checks creation, replacement, partial updates, preservation after errors,
XML output, search, deletion and 404. Maven packages the app separately from
these HTTP tests. Stop with Ctrl+C. Records live in memory until restart.

## Error response samples

Send JSON to http://127.0.0.1:18230/books using POST with Content-Type and
Accept set to application/json. For a successful example, send
`{"title":"River","author":"Sam","isbn":"9780306406157"}` and expect 201
with a generated id and Location header.

### Missing author, blank title and incorrect check digit

Send `{"title":" ","isbn":"9780306406158"}`. Expect HTTP 400 with
application/problem+json. Field order can vary.

```json
{
  "type": "about:blank",
  "title": "Bad Request",
  "status": 400,
  "detail": "Check the fields listed in errors.",
  "instance": "/books",
  "errors": [
    {"field":"isbn","message":"must be a valid ISBN-10 or ISBN-13"},
    {"field":"title","message":"must not be blank"},
    {"field":"author","message":"must not be blank"}
  ]
}
```

### Malformed JSON

Send a single opening brace. Expect HTTP 400 with application/problem+json.

```json
{
  "type": "about:blank",
  "title": "Bad Request",
  "status": 400,
  "detail": "Check the fields listed in errors.",
  "instance": "/books",
  "errors": [
    {"field":"body","message":"provide a valid JSON object with text fields"}
  ]
}
```

Proposed commit message is `day-30: validation-error-handling`.
