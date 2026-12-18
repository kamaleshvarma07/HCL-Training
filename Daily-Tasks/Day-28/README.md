# Day 28 — Books REST API

Daily Plan row 29 in PROJECT LIST & RUBRICS (2).xlsx calls for in-memory CRUD, query search and Postman tests.

POST /books accepts `{"title":"River","author":"Sam"}` and returns 201 with the new ID and Location.
GET /books lists records. Try `GET /books?title=ive&author=sa` for case-insensitive partial matches on both fields.
GET /books/{id} reads one book. PUT at the same URL replaces both fields. These return 200.
DELETE returns 204 without a body. Missing books return 404 and blank or missing fields return 400.
The controller stores request records by ID and adds the ID when building each response.

## Run and test

Use JDK 21 and Maven in this folder. Restarting clears the in-memory records.

```powershell
mvn package
java -jar target/books-1.0.jar --server.address=127.0.0.1 --server.port=18228
```

Import [the collection](books.postman_collection.json) in Postman and run it in order against the fresh server.
The first request saves the ID for later requests. Alternatively, with Newman installed, run
`newman run books.postman_collection.json` in a second terminal in this folder. Stop the server with Ctrl+C.

## Endpoint test evidence

Newman passed 11 of 11 requests. Creation returned 201 and the expected Location. List, read, combined search, empty search and replacement returned 200. Invalid creation returned 400. Deletion returned an empty 204. Subsequent GET, PUT and DELETE returned 404.
