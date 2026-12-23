# Day 32 - Spring Data JPA, Part 1

Daily Plan row 33 asks for a MySQL-backed Books API with JPA entities,
repositories, derived queries, JPQL and a Flyway migration. The acceptance
check is that saved data survives an application restart.

## How the data flows

- Book and Author are @Entity classes. Their @Id fields use IDENTITY so MySQL
  assigns IDs. The books.author_id foreign key connects many books to one writer.
- [V1__create_books.sql](src/main/resources/db/migration/V1__create_books.sql)
  creates both tables. Flyway records each successful version in
  flyway_schema_history. Add another numbered migration for future changes.
  Hibernate ddl-auto=validate checks mappings without recreating tables.
- [AuthorRepository](src/main/java/com/hcltraining/AuthorRepository.java)
  extends JpaRepository. The Java field author maps to the name column.
  findByAuthorContainingIgnoreCase finds authors by partial name.
- [BookRepository](src/main/java/com/hcltraining/BookRepository.java)
  uses derived methods to filter by title and matching writers. Its @Query
  uses JPQL entity properties to fetch books for one author. Native SQL would
  use the actual table and column names instead.
- BookController uses a transaction for each operation. It reuses authors by
  exact name and returns DTOs so database internals stay out of the API.
  A known author remains after the last book is deleted.

## Run locally

Use JDK 21, Maven, MySQL 8.0.17+ and Node.js 18+. Use a dedicated test database.
In a MySQL session with permission to create databases, run

```sql
CREATE DATABASE books_day32 CHARACTER SET utf8mb4;
```

Use a local MySQL account with schema creation and read/write privileges on
books_day32. Supply its credentials privately in PowerShell. The default JDBC
URL is jdbc:mysql://127.0.0.1:3306/books_day32. Set BOOKS_DB_URL if needed.
Keep the database outside the Maven build directory for normal use.

From Daily-Tasks/Day-32 run

```powershell
$login = Get-Credential -Message 'MySQL account for books_day32'
$env:BOOKS_DB_USER = $login.UserName
$env:BOOKS_DB_PASSWORD = $login.GetNetworkCredential().Password
mvn package
java -jar target/books-1.0.jar
```

Flyway applies V1 on first startup. Open [Swagger UI](http://127.0.0.1:18232/swagger-ui.html)
or send JSON to http://127.0.0.1:18232/books. POST with
`{"title":"River","author":"Sam"}` returns 201 with id and authorId.
GET /books?author=AM returns River. Use the returned authorId in
GET /authors/{id}/books to exercise the JPQL query.

## Verify persistence

1. In a second terminal in this folder run the following commands.

   ```powershell
   node test-api.cjs
   node test-persistence.cjs save
   ```

2. Expect 27 passing HTTP requests. The save step creates two books for one
   author, updates one title and writes their expected values to
   target/persistence-test.json.
3. Stop Java with Ctrl+C in the first terminal. Keep MySQL running. Restart
   with `java -jar target/books-1.0.jar` using the same database. Do not run
   Maven clean between phases. Flyway should report the schema is up to date.
4. In the second terminal run `node test-persistence.cjs verify`. It compares
   IDs and values, checks mixed-case search and the nested author endpoint,
   then deletes the two test books and checks for an empty list.

For an independent check run these queries before the verify step.

```sql
USE books_day32;
SELECT version, success FROM flyway_schema_history;
SELECT id, title, author_id FROM books;
```

Expect version 1 with success 1 and rows for Ocean and Sky with the same
author_id. Generated IDs vary. HTTP tests run separately from Maven. The
tests retain author records. This training model treats identical author
names as the same person and does not distinguish namesakes.
