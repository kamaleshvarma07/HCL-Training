# Day 31 - API Documentation

Daily Plan row 32 asks for Swagger UI, examples for every Books API operation,
documented errors and a validated [openapi.json](openapi.json) export.

## Start the application

Use JDK 21 and Maven in Daily-Tasks/Day-31. Run these PowerShell commands.

```powershell
mvn package
java -jar target/books-1.0.jar
```

Open [Swagger UI](http://127.0.0.1:18231/swagger-ui.html) while the server is running.
The [live OpenAPI JSON](http://127.0.0.1:18231/v3/api-docs) describes the same API.
The server listens on localhost only. Stop it with Ctrl+C. Restarting clears all books.

## How to read the specification

This is a code-first API. Springdoc reads the controller mappings and annotations
to generate OpenAPI 3.0.1. A contract-first project would define the specification
before implementing the controller. Swagger UI renders the contract and can send
requests to the running application.

Look under paths for a URL and then an HTTP method. @Operation explains the
operation, @Parameter supplies example IDs and filters, @ApiResponse describes
the result and @Schema documents DTO fields. BookDocumentation adds shared
request and response examples. Follow a $ref into components.schemas for the
reusable BookRequest and BookResponse definitions.

## Try all seven operations

Start fresh. Expand an operation, select **Try it out**, use the example and
select **Execute**. Request JSON for the examples below. For XML, change the
response media type. Write requests accept JSON only.

| Request | Example input | Expected result |
| --- | --- | --- |
| POST /books | `{"title":"River","author":"Sam","isbn":"9780306406157"}` | 201, id 1 and authorId 1 |
| GET /books | title=riv and author=sam | 200, list containing River |
| GET /books/1 | id 1 | 200, River |
| GET /authors/1/books | authorId 1 | 200, Sam's books |
| PUT /books/1 | `{"title":"River","author":"Sam","isbn":"9780306406157"}` | 200, full replacement |
| PATCH /books/1 | `{"title":"Sea"}` | 200, Sea with the same author and ISBN |
| DELETE /books/1 | id 1 | 204, empty body |

POST with `{"title":"","author":"Sam"}` returns 400 with a title error.
GET /books/999 returns 404 if that ID is missing. Both examples appear under
application/problem+json. Unsupported response formats return 406. Sending
text/plain instead of JSON on writes returns 415.

## Export and verify

Use Node.js 18+ and npm in a second terminal. To refresh the export after
changing the documented API, run the following command in the Day 31 folder.

```powershell
node -e "fetch('http://127.0.0.1:18231/v3/api-docs').then(r=>r.json()).then(s=>require('fs').writeFileSync('openapi.json',JSON.stringify(s,null,2)+'\n'))"
```

Run the checks on a freshly started server before creating any books manually.

```powershell
npx --yes --package=@apidevtools/swagger-cli@4.0.4 swagger-cli validate openapi.json
node test-docs.cjs
node test-api.cjs
```

The validator checks the format and references. Expect "openapi.json is valid".
The documentation test compares the export with the live specification, checks
the UI resources and exercises seven JSON examples plus two problem responses.
The API regression script expects 27 passing requests. These scripts use HTTP
and do not automate browser interaction. Maven builds the JAR separately.
