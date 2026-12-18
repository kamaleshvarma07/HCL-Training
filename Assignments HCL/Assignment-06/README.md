# Assignment 6 — Student REST API

Assignment (1).pdf asks for student management, separate layers, validation, centralized errors and OpenAPI.
See [openapi.yaml](openapi.yaml) for the request and response schemas.

POST /students accepts `{"name":"Mia","email":"mia@example.org"}`. GET /students lists records.
Use /students/{id} to GET, PUT, PATCH or DELETE a record. PUT requires both fields.
PATCH accepts one or both fields. For example, `{"name":"A"}` preserves the existing email.

StudentController receives JSON and applies @Valid to the input DTOs.
StudentService handles updates and maps Student entities to StudentResponse.
StudentRepository assigns IDs and stores records. ApiErrors uses @ControllerAdvice to return JSON errors for invalid requests and missing students.
PATCH, validation and centralized errors are included here because Assignment 6 explicitly requires them.

Codex assisted with implementation, documentation and tests. Live tests caught a rejected name-only PATCH. The corrected DTO accepts omitted fields and rejects explicit nulls.

## Run and test

Use JDK 21 and Maven in this folder. Restarting clears the in-memory records.

```powershell
mvn package
java -jar target/students-1.0.jar --server.address=127.0.0.1 --server.port=18206
```

Import [the collection](students.postman_collection.json) in Postman and run it in order against the fresh server.
The first request saves the ID for later requests. Alternatively, with Newman installed, run
`newman run students.postman_collection.json` in a second terminal in this folder. Stop the server with Ctrl+C.

## Endpoint test evidence

Newman passed 18 of 18 requests. Create returned 201 with Location. List, read, replace and a one-character name patch returned 200. Seven invalid writes returned 400, including empty and null patches. GET confirmed the record was unchanged after those errors. DELETE returned an empty 204. GET, PUT, PATCH and DELETE on the deleted ID returned 404.
