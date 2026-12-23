# Day 35 - Project Build Day, Service 1

This standalone Module 6 exercise consolidates the Books API. Day 33 already
covered authors, books, loans, MySQL and rollback, making it a closer fit than
the Day 34 member CRUD example. This choice does not designate a PEBT service.
The official pair review and Concept Mandate sign-off remain open.

- [Requirements and status](CHECKLIST.md)
- [AI-assisted review](REVIEW.md)
- [Draft pull request](PR.md)

## Run and test

Use Java 21, Maven, MySQL 8.0.17+ and Node.js 18+. Create a dedicated database
in a MySQL session and use an account with schema and data privileges there.
The tests insert and delete real records. Do not use a shared database.

```sql
CREATE DATABASE books_day35 CHARACTER SET utf8mb4;
```

From Daily-Tasks/Day-35 in PowerShell run

```powershell
$login = Get-Credential -Message 'MySQL account for books_day35'
$env:BOOKS_DB_USER = $login.UserName
$env:BOOKS_DB_PASSWORD = $login.GetNetworkCredential().Password
mvn package
java -jar target/books-1.0.jar
```

Set BOOKS_DB_URL before the build if the server differs from
jdbc:mysql://127.0.0.1:3306/books_day35. Flyway applies V1 and V2. Hibernate
validates the tables. Maven runs BooksTest against the same database.

In a second terminal in this directory run

```powershell
node test-api.cjs
node test-loans.cjs
node test-review.cjs
```

Expect 27 CRUD and validation requests, 12 loan and paging requests and
9 documentation and review requests. Stop Java with Ctrl+C. The HTTP checks
leave author rows. MySQL persists data across restarts.

## Explore the service

Open [Swagger UI](http://127.0.0.1:18235/swagger-ui.html) or inspect
[OpenAPI JSON](http://127.0.0.1:18235/v3/api-docs). Send JSON bodies to
http://127.0.0.1:18235. Substitute the returned IDs below.

| Operation | Example | Expected |
| --- | --- | --- |
| POST /books | `{"title":"River","author":"Sam"}` | 201 and Location |
| GET /books | ?author=sa&page=0&size=10&sort=title&direction=asc | 200 and page totals in headers |
| GET /books/1 | Accept application/xml | 200 XML |
| PUT /books/1 | `{"title":"Lake","author":"Sam"}` | 200 full replacement |
| PATCH /books/1 | `{"title":"Sea"}` | 200 with author preserved |
| GET /authors/1/books | Use authorId | 200 list |
| POST /loans | `{"bookIds":[1]}` | 204 or 409 if already borrowed |
| GET /loans/1 | Use book ID | 200 with borrowed and version |
| DELETE /books/1 | Use book ID | 204 then GET returns 404 |

BookController handles HTTP and delegates to BookService. BookDtos keeps
request validation separate from the JPA entities. Title and author are
required for creation and replacement. ISBN is optional and checksum-validated.
PATCH checks the merged record. BookAdvice returns field errors for bad input.
The list defaults to 20 rows and allows 1 to 100.

BorrowService flushes each change inside one transaction. If the second book
is unavailable the first update rolls back. BooksTest checks the saved version
and availability after the failure. Borrowing tracks availability only. This
exercise does not model borrowers or returns, and treats exact author names
as unique.
