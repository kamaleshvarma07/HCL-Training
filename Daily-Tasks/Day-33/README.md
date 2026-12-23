# Day 33 - Spring Data JPA, Part 2

Daily Plan row 34 covers entity relationships, pagination, sorting, transactions
and optimistic locking. The hands-on deliverables are [BorrowService](src/main/java/com/hcltraining/BorrowService.java)
and a reproducible rollback demonstration. The main list must avoid N+1 queries.

## Build and run

Use JDK 21, Maven, MySQL 8.0.17+ and Node.js 18+. Use an empty, dedicated
MySQL database and a local account with schema and data privileges on it.
Create the database in a MySQL session before running Maven.

```sql
CREATE DATABASE books_day33 CHARACTER SET utf8mb4;
```

From Daily-Tasks/Day-33 in PowerShell, enter your MySQL credentials at the prompt.
The default JDBC URL is jdbc:mysql://127.0.0.1:3306/books_day33. Set
BOOKS_DB_URL for a different test server. Both the build and app use this database.

```powershell
$login = Get-Credential -Message 'MySQL account for books_day33'
$env:BOOKS_DB_USER = $login.UserName
$env:BOOKS_DB_PASSWORD = $login.GetNetworkCredential().Password
mvn package
java -jar target/books-1.0.jar
```

Flyway creates authors and books with V1 and adds borrowed and version with V2.
Hibernate validates the mappings. Maven runs three database integration tests.
Leave the server running for the HTTP tests. Stop with Ctrl+C afterwards.

## List books without N+1 queries

Book.writer owns the author_id foreign key through @ManyToOne. Author.books
uses @OneToMany(mappedBy = "writer") for the inverse direction. Both are lazy.
An author can have many books, but each book has one author in this model.
A many-to-many mapping would require a different model. Deleting a book
keeps its author, so this relationship does not cascade deletes.

Try GET /books?page=0&size=2&sort=title&direction=desc on
[the local API](http://127.0.0.1:18233/swagger-ui.html). Pages start at 0,
size defaults to 20 (1 to 100), sort accepts id or title, and direction is
asc or desc. Title ties use id. Optional title and author filters match
partial text ignoring case. The response is an array. X-Total-Count and
X-Total-Pages give the totals.

PageRequest combines the requested page and Sort. Accessing each lazy author
separately could trigger another SELECT per writer. BookRepository.search
uses JOIN FETCH on the to-one relationship to read the writer in the same
query. The count query omits the fetch. BooksTest measures two statements for
a full page with distinct writers and zero secondary entity fetches. A short
page may need only one statement when Spring can infer the total.

## Rollback demo

In a second terminal in this folder run

```powershell
node test-api.cjs
node test-loans.cjs
```

Expect 27 regression checks and 12 additional HTTP checks. The second script
creates two books and uses their generated IDs. To repeat manually, use the
following sequence with two fresh IDs in place of 11 and 12. Send JSON for POST.

| Request | Body | Expected result |
| --- | --- | --- |
| POST /loans | `{"bookIds":[12]}` | 204, book 12 borrowed |
| POST /loans | `{"bookIds":[11,12]}` | 409, book 12 already borrowed |
| GET /loans/11 | | borrowed false, version 0 |
| GET /loans/12 | | borrowed true, version 1 |

BorrowService.borrow uses @Transactional with default REQUIRED propagation.
It joins an existing transaction or starts one. A flush sends the first update
to MySQL. The second book causes a runtime exception, so Spring rolls back
the entire batch. A missing book also cancels the batch with 404. Checked
exceptions need an explicit rollback rule if they should cancel a transaction.

## Version conflict and evidence

[BooksTest](src/test/java/com/hcltraining/BooksTest.java) checks that one SQL
update ran before rollback and reloads the first row outside the failed
transaction. Another test keeps a version 0 copy, commits a borrow that
increments @Version to 1 and attempts to save the stale copy. Spring raises
OptimisticLockingFailureException and the committed title and loan state survive.
Repeat these tests with `mvn test` using the same environment variables.

The exercise tracks availability only. There is no borrower identity or return
workflow. HTTP scripts remove their books and leave author rows in the test
database. Use a dedicated test database because these tests write real data.
