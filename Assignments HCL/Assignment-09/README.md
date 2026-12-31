# Assignment 9 — Logging and monitoring

Use JDK 21 and Maven 3.9 in this folder.

```sh
mvn clean test
mvn verify
java -jar target/assignment-09-1.0.jar
```

In another terminal run `curl -i "http://localhost:8080/stock?quantity=50"`.
Expect HTTP 200 and true. Try 51 for false and 0 for HTTP 400.
The service models 50 units on hand. The controller accepts whole quantities
from 1 through 100 without leading zeros.

Match X-Request-ID to requestId in the console. RequestFilter generates a UUID
instead of trusting caller input. Its MDC scope closes on exit, keeping IDs
off the next request on the same thread. This example uses synchronous calls.

SLF4J emits INFO at readiness (no request yet) and on successful checks,
WARN for invalid input and ERROR for a service exception (HTTP 500).
StockTest injects that exception using a spy. Fixed event messages omit
request values, headers and exception text. Tests check that marker values
stay out of the captured logs and MDC clears after handling requests.

See [Maven results](evidence.txt), [reviewed test log extract](sample-logs.txt)
and [monitoring checklist](monitoring.md). The extract selects application
events from verify and excludes build output and machine paths.

Codex assisted with implementation, tests and documentation. Verification
used Maven, MockMvc and a packaged application smoke check.
