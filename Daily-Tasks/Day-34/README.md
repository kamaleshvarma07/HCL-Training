# Day 34 - AI Integration (Spring Boot)

Daily Plan row 35 asks for one Copilot-generated CRUD module and a review
that finds and fixes at least five REST or validation issues. This exercise
uses library members. Read the [prompt](evidence/prompt.txt), compare
[Copilot's draft](evidence/copilot.md) with src/main/java and follow the
[seven findings](AI-USAGE.md) to their tests.

## How a request travels

MemberController reads JSON into MemberRequest. @Valid runs Bean Validation
before the service writes anything. MemberAdvice reports field errors as
ProblemDetail. MemberService groups writes into transactions and converts
Member entities into MemberResponse DTOs. MemberRepository inherits database
operations from JpaRepository. An in-memory H2 database keeps the exercise
self-contained. Restarting clears all records.

## Build and run

Use Java 21 and Maven from Daily-Tasks/Day-34. The build runs seven Spring
Boot tests using MockMvc and H2. Copilot is not needed to run the application.

```powershell
mvn package
java -jar target/members-1.0.jar
```

Use a fresh server and run the following in a second terminal with Node.js 18+.

```powershell
node test-api.cjs
```

Expect nine requests with statuses 400, 201, 409, 200, 400, 200, 200, 204
and 404. The script deletes the member it creates. Stop Java with Ctrl+C.
The generation environment on the original machine stores local CLI state
under target, so running Maven clean there would remove that local state.

## Manual API examples

Base URL is http://127.0.0.1:18234/api/members. Send application/json.
Use the ID returned by POST in place of 1 below.

| Request | Input | Expected response |
| --- | --- | --- |
| POST /api/members | `{"name":"Sam","email":"sam@example.org"}` | 201, member JSON and Location header |
| GET /api/members?page=0&size=20 | No body | 200, JSON array ordered by ID |
| GET /api/members/1 | No body | 200, one member |
| PUT /api/members/1 | `{"name":"Lee","email":"lee@example.org"}` | 200, updated member |
| DELETE /api/members/1 | No body | 204, empty response |
| GET /api/members/1 after deletion | No body | 404 |

Pages start at zero and size ranges from 1 to 100. A blank name or malformed
email returns 400 with an errors array. Duplicate email returns 409.
Uniqueness uses H2's default string comparison. This training app does not
verify mailbox ownership and does not persist data across restarts.
