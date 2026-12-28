# Assignment 8 — Backend Testing and Code Quality

The source is [Assignment (1).pdf](../../Project-Docs/Assignment%20%281%29.pdf), page 3, with general instructions on page 2. Submit this directory with the linked PEBT test sources in the same repository. The PDF requests test sources, reports, coverage and a short defect/quality summary.

## Official checklist and gaps

| Requirement | Before | Evidence |
|---|---|---|
| JUnit 5 grade calculator or student service | Assignment 02 graded marks using a different scale | [StudentService](src/main/java/com/hcltraining/assignment8/StudentService.java) and [StudentServiceTest](src/test/java/com/hcltraining/assignment8/StudentServiceTest.java) |
| Parameterized boundaries | Earlier grade cases omitted 74 and 75 | Six CSV rows exercise both endpoints and both sides of each threshold |
| Mock repository and verify service | PEBT already mocked finance repositories | Student service tests check a lookup for 65 marks, missing data and no lookup for an invalid ID |
| REST integration or MockMvc | Already covered | [FinanceApiTest](../../Project/Personal-Expense-Budget-Tracker/src/test/java/com/hcltraining/api/FinanceApiTest.java) and [OfflineApiTest](../../Project/Personal-Expense-Budget-Tracker/src/test/java/com/hcltraining/api/OfflineApiTest.java) |
| Coverage and limitations | No assignment report | [JaCoCo CSV](evidence/jacoco.csv) and [HTML archive](evidence/jacoco.zip), extract and open jacoco/index.html |
| Quality scan and severity | No assignment scan | Maven PMD during verify, see results below |

## Approach

The PDF suggests boundary marks without specifying grades. This example uses FAIL for 0–49, PASS for 50–74 and DISTINCTION for 75–100. Outside that interval the service throws IllegalArgumentException. Missing marks raise NoSuchElementException because zero is a valid score.

JUnit 5 executes assertions and checks exceptions. Each CsvSource row runs independently with an expected grade. Mockito supplies controlled repository results and verifies which lookups occurred. MockMvc sends simulated HTTP requests through the controllers and services with mocked persistence. Account creation and retrieval expect 201 and 200. Invalid input expects 400 and no save. The offline Spring Boot tests explicitly block database connections.

## Reproduce with Java 21 and Maven

From this directory in PowerShell run

```powershell
mvn clean test
mvn verify
Set-Location '../../Project/Personal-Expense-Budget-Tracker'
mvn test
mvn verify '-Dpebt.browser=C:/Program Files/Google/Chrome/Application/chrome.exe'
```

The browser property enables the optional headless Swagger check. Adjust its path for another machine. The evidence directory preserves the submission reports across clean builds. Maven output is redacted for local paths and usernames.

## Defect and quality summary

JaCoCo recorded 14/14 executable lines and 10/10 branches in the student module. This measures executed code. It cannot establish correct expectations, exhaustive business behavior, live persistence or production readiness. PEBT is outside these percentages.

AI assistance disclosure — Codex read the assignment, inspected existing tests, wrote the student example and build configuration, ran verification and prepared the evidence. No instructor approval is implied.

The initial [PMD scan](evidence/pmd-before.xml) flagged TooManyStaticImports in StudentServiceTest. For this review PMD priorities 1, 2, 3 and 4–5 map to Critical, High, Medium and Low respectively. This priority 3 readability issue was corrected by qualifying Mockito calls. See the [final scan](evidence/pmd.xml). The scanner covers assignment production and test Java under the plugin default rules. Report navigation warnings concern missing cross-links.

[Clean test](evidence/clean-test.log) and [verify](evidence/verify.log) exercise the same 10 cases. The [default PEBT run](evidence/pebt.log) skipped the optional browser test. [PEBT verify](evidence/pebt-verify.log) passed all 13 including Chrome. No functional defect was observed in these cases. The important distinction is that verifying no save after a rejected expense checks a side effect that the HTTP response alone cannot establish.
