# Day 29 - RESTful API Development, Part 2

The Daily Plan in PROJECT LIST & RUBRICS (2).xlsx, row 30, asks us to extend
the Books API and update its [Postman collection](books.postman_collection.json).
The two completion checks are partial updates and working content negotiation.
This standalone hands-on exercise uses a copy of Day 28. The separate capstone
task is outside this folder.

## Objectives and concepts

- Request the same book as JSON or XML using the Accept header.
- Change only selected fields with PATCH and verify the other fields survive.
- Navigate from an author to that author's books using a nested resource.
- Retain CRUD and case-insensitive title and author searches.

Content-Type describes the request body. The controller's consumes setting
accepts JSON for POST, PUT and PATCH. Accept selects the response format from
the produces setting. Spring uses Jackson for JSON and BookXmlConverter for XML.
The converter writes a single book or wraps a list in a books element. It uses
Java's XML writer to escape special characters.

API versioning was also a session topic. A future incompatible change could use
a URL such as /v2/books, a version header or a versioned media type. This
exercise keeps the original URLs so existing clients can still use them.

## Run and test

Use JDK 21 and Maven. From Daily-Tasks/Day-29 in PowerShell, run

```powershell
mvn package
java -jar target/books-1.0.jar --server.address=127.0.0.1 --server.port=18229
```

BooksApplication starts the server. Wait for "Started BooksApplication".
Import the collection into Postman and run it in order on a fresh server.
It stores IDs from earlier responses. With Node.js and npm, you can also run
the same checks in a second terminal from this directory.

```powershell
npx --yes newman@6 run books.postman_collection.json
```

Stop with Ctrl+C. Restart to clear all in-memory data before manual examples.

## Example requests and expected results

Use http://127.0.0.1:18229 as the base URL. Select raw JSON in Postman for
request bodies. Start with Accept set to application/json.

| Request | Body or setting | Expected result on a fresh server |
| --- | --- | --- |
| POST /books | `{"title":"River","author":"Sam"}` | 201, Location /books/1, id 1 and authorId 1 |
| GET /books?title=ive&author=sa | | 200, array containing River |
| PATCH /books/1 | `{"title":"Sea"}` | 200, title changes and Sam remains |
| GET /books/1 | Accept application/xml | 200, XML shown below |
| GET /authors/1/books | Accept application/json | 200, array containing only Sam's books |
| PUT /books/1 | `{"title":"Sky","author":"Lee"}` | 200, replaces both fields |
| GET /authors/1/books | Accept application/json | 200, empty array |
| DELETE /books/1 | | 204, empty body |
| GET /books/1 | | 404 |

After PATCH, the JSON response and the following XML read describe the same book.

```json
{"id":1,"title":"Sea","author":"Sam","authorId":1}
```

```xml
<book><id>1</id><title>Sea</title><author>Sam</author><authorId>1</authorId></book>
```

BookController uses the existing values for omitted PATCH fields and validates
the merged book before saving. Empty changes, unknown keys, nulls, non-string
values and blank fields return 400. Unknown IDs return 404. Unsupported Accept
values return 406 and unsupported request body types return 415.

The original API identifies authors by name. Here each distinct spelling
gets a stable ID until restart. Two people with exactly the same name share an
ID in this exercise. Changing a book's author updates its membership in the
nested lists. A known author can have zero books.

## Verification

Maven packaged the executable JAR successfully. Newman ran 29 requests and
29 assertions with zero failures against the running JAR. The collection covers
CRUD, search, JSON and XML, XML escaping, title-only and author-only changes,
invalid patches, author filtering, missing resources and media type errors.
These are HTTP integration tests. There is no separate JUnit suite.
