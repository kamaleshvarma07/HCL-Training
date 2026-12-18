# Personal Expense & Budget Tracker

**Review build** — The [Spring Boot API guide](#spring-boot-api-guide) covers setup, read-only Swagger practice, endpoint contracts and test evidence. The original Java console remains available independently.

## Description
A personal finance application that allows users to manage income and expenses across multiple accounts, set monthly category budgets, receive overspending alerts, and view spending insights.

## Main Features
- Multiple accounts
- Income and expense management
- Monthly category budgets
- Overspending alerts
- Recurring transactions
- CSV import/export
- Spending charts and insights

## Project
This project is being developed as part of HCLTech Java Full Stack Training.

## Proposed Methodology
The project will be developed incrementally, following the training plan and validating each step before building on it:

1. **Requirement analysis:** review the project requirements, user needs, and non-functional requirements (NFRs) to define the scope and acceptance criteria.
2. **System and architectural design:** identify the application layers, logical modules, data entities, and API boundaries before implementation.
3. **Incremental implementation of functional modules:** implement and refine one feature area at a time, such as accounts and transactions, then budgets and alerts.
4. **Testing and validation:** check each module against its requirements, including error cases and relevant performance or data integrity criteria.
5. **Integration and version control:** integrate validated modules, resolve interface issues, and use Git to track the project history.
6. **Future enhancement according to the Master Daily Plan:** add the planned backend, persistence, security, frontend, and integration work as those topics occur in the training sequence.

This approach makes progress reviewable: each increment can be exercised and corrected before the next feature depends on it. The stages describe the proposed project workflow; they do not imply that every stage or feature is already complete.

## Requirements
The following are the JFS-20 requirements from the Project Catalog. They describe required behavior, not a claim that all behavior is implemented in the current application.

### Functional requirements

- **FR1:** User can create accounts with opening balances.
- **FR2:** User can add, edit, and delete transactions.
- **FR3:** System maintains running account balances.
- **FR4:** User can define recurring transactions.
- **FR5:** User can set category budgets per month.
- **FR6:** System alerts at 80% and 100% of budget.
- **FR7:** User can import transactions from CSV.
- **FR8:** User can view monthly trends and category charts.

The catalog also includes multiple accounts (cash, bank, card), transaction categories and tags, CSV export, and shared household budgets (invite member) in its feature description.

### Non-functional requirements

- **NFR-P1:** Users can access only their own data or data shared with them (ownership checks).
- **NFR-P2:** CSV import validates each row and reports errors without partial data corruption.
- **NFR-P3:** Dashboard response time is under one second for five years of data.
- **NFR-P4:** Use `BigDecimal` for monetary amounts.

These NFRs are requirements to verify as the full system is built; the current in-memory console application does not establish that access control, robust CSV import, or dashboard performance criteria are met.

## Proposed Methodology and Architectural Design
The full design includes a planned React UI. The console and Spring Boot API are separate entry points. They do not share runtime state.

### Presentation Layer
A planned React frontend will provide dashboard, account management, transactions, budgets, alerts, and reports screens. It will communicate with the backend using HTTP requests and JSON responses.

### Backend / Application Layer
The Spring Boot backend implements four resources in one application. The following modules describe the wider target architecture, including future functionality.

### Functional Modules

1. **Auth & User:** registration, login, roles, and access control.
2. **Accounts & Transactions:** account creation, income and expense entry, transaction create/read/update/delete operations, and running balances.
3. **Budgets & Alerts:** monthly category budgets and alerts at 80% and 100% of a budget.
4. **Recurring Engine:** recurring transaction rules and scheduled processing.
5. **Insights & Reports:** CSV import/export, monthly trends, and category charts.

### Data / Persistence Layer
The API uses JPA mappings for the existing MySQL tables defined in [schema.sql](sql/schema.sql). Actual persistence on the Workbench-managed server still requires live verification.

### Proposed Architecture Diagram

```mermaid
flowchart TB
    UI[React Frontend<br/>Dashboard · Accounts · Transactions · Budgets · Alerts · Reports]
    API[Spring Boot REST API]
    CORE[Authentication · Authorization · Request Validation · Business Logic]
    subgraph BACKEND[Backend logical modules]
        AUTH[Auth & User]
        AT[Accounts & Transactions]
        BA[Budgets & Alerts]
        REC[Recurring Engine]
        IR[Insights & Reports]
    end
    DB[(MySQL)]
    UI -->|HTTP requests / JSON responses| API
    API --> CORE
    CORE --> AUTH
    CORE --> AT
    CORE --> BA
    CORE --> REC
    CORE --> IR
    AUTH --> DB
    AT --> DB
    BA --> DB
    REC --> DB
    IR --> DB
```

### Proposed Full-System Workflow Example
This is an example of the intended full web workflow; it does not claim that this complete frontend-to-database workflow already exists.

1. A user records a **₹2,000 food expense** against a **₹5,000 monthly food budget** in the React frontend.
2. The frontend submits the expense to the backend through an HTTP request with a JSON body.
3. The backend validates the request and applies authorization and transaction business rules.
4. The transaction is stored in the relational database.
5. The backend recalculates the current-month food budget total. At ₹2,000 spent, the total is 40% of the limit.
6. When monthly food spending reaches **₹4,000** (80% of ₹5,000), the 80% budget alert is triggered.
7. The backend returns the updated account balance and budget status to the frontend, which refreshes the dashboard.

## Technology Stack

| Component | Technology | Status |
|---|---|---|
| Frontend | React | Planned in the Master Daily Plan; not present in the current project tree |
| Backend | Java 21, Spring Boot 3.5.12 | Console and API entry points |
| API | REST, JSON, Springdoc 2.8.16 | Four resources, Swagger in dev |
| Database | MySQL, JPA | Existing database required for API, console still uses memory |
| Build | Maven | Currently used; `pom.xml` targets Java 21 |
| Version control | Git, GitHub | Git repository is present; GitHub hosting is not verified here |

## Current Implementation and Planned Full System

### Current implementation (verified from the project source)

- Java 21 console application with a menu-driven `Main` class.
- Maven build configuration.
- Object-oriented model and service classes, with Java Collections including `List`, `Set`, `Queue`, and `Map` in the in-memory service.
- `BigDecimal` for monetary amounts and calculations.
- Custom exceptions for invalid transaction amounts and insufficient funds, alongside argument validation.
- In-memory storage; application state is not persisted across restarts.
- Account creation with opening balances, transaction add/edit/delete, running balances, recurring rules and due processing, monthly category budgets, and 80%/100% threshold evaluation are implemented in the console application.
- Transaction CSV import and text-based monthly trends and category charts are available under options 7 and 8. The [CSV schema and sample](docs/Transaction-Csv.md) describe both options.
- The API verifies bearer tokens and checks active household membership. It does not issue logins or manage invitations.

### Planned full-system features

- React frontend.
- Additional APIs for recurring rules, invitations, saved alerts and reports.
- Live database integration verification, concurrency and performance tests.
- Registration and login with a trusted token issuer.
- Validated CSV import/export.
- Charts and spending insights.

The requirements and proposed architecture above guide future development; they should not be read as completed functionality until the corresponding implementation and verification are in place.

## Spring Boot API guide

### Start here without a database

Use PowerShell from the HCL-Training root. Install nothing if Java 21 and Maven are already available. The first build needs Maven Central access.

```powershell
Set-Location "Project/Personal-Expense-Budget-Tracker"
java -version
mvn -version
mvn -B compile
mvn -B test
mvn -B package
```

Check that Maven reports Java 21. Compilation checks the source, test runs the offline suite, and package builds `target/personal-expense-budget-tracker-1.0-SNAPSHOT.jar`. Look for BUILD SUCCESS. If dependencies fail to download, check Maven Central access and Maven proxy settings. For failed tests inspect `target/surefire-reports`. The optional browser check is skipped unless a browser executable is supplied. To reproduce the reviewed build with Chrome installed at this path, run the following from the project directory.

```powershell
mvn -B package "-Dpebt.browser=C:/Program Files/Google/Chrome/Application/chrome.exe"
```

If Chrome is elsewhere, use its actual executable path. The browser check uses a separate profile below target. No Workbench connection is needed. Run the original console after compiling with `java -cp target/classes Main`. Expect the menu. If the CSV resource is missing, check that you ran Maven from this project and that target/classes contains seed-accounts.csv.

### Existing MySQL connection

**Stop before starting the application until the exact schema name and JDBC URL are confirmed.** Workbench is the client. Use the MySQL server host, port and schema from its existing connection. Do not run setup, seed, alteration or workshop scripts against existing data. Do not include credentials in the URL or share them in chat.

Use a MySQL account with SELECT permission only for the initial demonstration. After confirmation, these optional read-only Workbench queries check the selected database and help identify an authorized ACTIVE membership. Use your own membership only. If the schema is missing, incorrect or has no appropriate membership, stop and ask its owner.

```sql
SELECT DATABASE(), VERSION();
SHOW TABLES;
SELECT user_id, household_id, member_role FROM household_member
WHERE invitation_status = 'ACTIVE' AND user_id = <your_numeric_user_id>;
```

Replace the angle-bracket placeholder before executing. Use MySQL 8 with enforced CHECK constraints. Hibernate validates mapped types at startup. It does not create tables, apply SQL scripts or guarantee that every constraint and index exists. Compare SHOW CREATE TABLE output with the reviewed scripts if startup reports a mismatch. Never change validate to update or create to bypass it.

### Run a read-only Swagger review

Use a fresh, private PowerShell window in the PEBT project directory. These prompts set process-local variables inherited by the Java process. They do not store a password in the repository or PowerShell history. Enter a confirmed URL shaped like `jdbc:mysql://HOST:PORT/SCHEMA`, using the server's required TLS settings. Do not enter the example literally.

```powershell
$env:PEBT_DB_URL = Read-Host 'Confirmed JDBC URL'
$env:PEBT_DB_USER = Read-Host 'Read-only MySQL username'
$pw = Read-Host 'MySQL password' -AsSecureString
$env:PEBT_DB_PASSWORD = [System.Net.NetworkCredential]::new('', $pw).Password
$userId = [int](Read-Host 'Your existing app_user ID')
$householdId = [int](Read-Host 'Your ACTIVE household ID')
$token = & ./docs/New-ReviewToken.ps1 -UserId $userId -HouseholdId $householdId
if (!$token) { throw 'No review token. Stop before starting the server.' }
$token | Set-Clipboard
java -jar target/personal-expense-budget-tracker-1.0-SNAPSHOT.jar --spring.profiles.active=dev
```

The [local helper](docs/New-ReviewToken.ps1) generates a random signing key if PEBT_JWT_SECRET is unset, then issues a 15-minute read-only token for this local review. It assumes the operator controls the server and is trusted. It is not a login system. Keep the key private. Use a private clipboard without sync or history. If script execution is blocked, use a trusted issuer or ask the machine administrator. Do not weaken execution policy. For regular deployments supply an independent Base64 signing key of at least 32 random bytes via PEBT_JWT_SECRET and use a trusted issuer. Do not use this development helper with a production key.

Look for Started PebtApplication and Tomcat on port 8080. An access denied error means the MySQL credentials or privileges need checking. Communications failures point to the host, port, TLS or server status. If 8080 is occupied set `$env:PEBT_PORT = '8081'` before launch and adjust the URLs. Only loopback is bound. The Spring dev profile enables Swagger. Maven's existing -Pdev and -Pprod profiles are separate build properties.

In a second PowerShell window, from any directory, check that the app is reachable. The first command should return UP when MySQL is healthy. The second opens the interactive API page.

```powershell
curl.exe -i http://127.0.0.1:8080/actuator/health
Start-Process 'http://127.0.0.1:8080/swagger-ui/index.html'
```

1. Click **Authorize**, paste only the token already copied, confirm and close the dialog. Clear the clipboard with `Set-Clipboard -Value ' '` after pasting. The JSON specification is at [v3/api-docs](http://127.0.0.1:8080/v3/api-docs).
2. Open GET /api/v1/accounts, choose **Try it out**, then **Execute**. Expect 200 with items, page, size, totalElements and totalPages. Empty items can be valid. Use an ID from your response for the individual GET.
3. Open GET /api/v1/transactions. Try page 0, size 5, sort amount, direction desc and an optional month in YYYY-MM format. Check the first page and change page to 1. Review GET categories and budgets the same way.
4. 401 means check the signing key, expiry and issuer. 403 means check membership and permission. A read-only token cannot submit changes. Stop with Ctrl+C, regenerate the token and restart if it expires. Close the private terminal afterward to release session variables.

### Endpoint reference

All paths start with `/api/v1`. Each collection accepts GET for a page and POST for creation. Append `/{id}` for GET, PUT and DELETE. A path variable identifies one record. Query parameters filter the list. All lists default to page 0 and size 20, maximum 100.

| Collection | Example request JSON for design review only | Rules |
| --- | --- | --- |
| /accounts | `{"name":"Everyday","type":"BANK","openingBalance":500.00}` | CASH, BANK or CARD. Nonnegative opening balance. Current balance is calculated. |
| /categories | `{"key":"groceries"}` | Global normalized key. Changes also require ADMIN. |
| /transactions | `{"accountId":1,"categoryId":2,"type":"EXPENSE","amount":25.00,"date":"2026-12-17","description":"Bus pass"}` | Positive INCOME or EXPENSE. Filter by accountId and month. Sort by date, amount or id, using direction asc or desc. |
| /budgets | `{"categoryId":2,"month":"2026-12","limit":200.00}` | Positive limit. Optional month filter. PUT preserves the category and month. The response includes spent and currentThreshold. |

These IDs are illustrative. Do not execute writes against existing records during review. Real writes require separate approval, appropriate database grants and a trusted signed JWT with the write scope. The HS256 token contract uses issuer pebt, expiry exp, numeric user ID as string sub and householdId. An ACTIVE OWNER or MEMBER is required. Only an administrator token with role ADMIN can change shared category data. Category changes affect every household. The existing database cascades transaction deletion to tag links and budget deletion to associated alerts.

GET and PUT return 200, POST returns 201 with Location, DELETE returns 204 without a body. Errors use ProblemDetail with an errors array. Expect 400 for invalid input, 401 for missing or invalid authentication, 403 for insufficient access, 404 for missing or out-of-household records, 409 for conflicts such as insufficient funds or duplicate budgets and 500 for unexpected failures. Raw SQL and stack traces are withheld.

### Where to read the code

Start in [com.hcltraining.api](src/main/java/com/hcltraining/api). PebtApplication starts Spring. The config package verifies tokens and configures OpenAPI. Controllers receive JSON, convert it to validated request records and call services through constructors. Services implement business decisions and atomic writes. Repositories translate Java queries into database operations. Entities describe rows. DTO response factories select only the fields clients should see. The exception package centralizes HTTP errors.

**Ledger example.** The service locks the account before changing its ledger. An expense cannot exceed available funds. Edits and deletions replay entries in insertion order, matching the console. An income received later cannot cover a shortfall earlier in the ledger. Budget spending includes only household expenses between the first day of the month and the exclusive start of the next month. Current threshold is 0, 80 or 100. The API does not insert saved alerts.

### Schema review and evidence

The [schema](sql/schema.sql) and [constraint script](sql/constraints.sql) are the mapping reference. The schema is consistent with 3NF under the documented dependencies. Each row stores scalar fields, membership depends on the full user/household pair, tags use a separate junction table, and category names and household details are stored once. Computed balances and budget spending stay out of base tables.

- app_user and household are joined by household_member. A household owns accounts, tags and budgets. Each txn references an account and category and may reference a recurring_rule. txn_tag connects entries to tags. alert uses budget ID and threshold together.
- The scripts define 11 primary keys, 14 foreign keys and 20 CHECK constraints. Unique keys include category, user email, monthly budget scope and recurring occurrence. Money uses DECIMAL(12,2) and Java BigDecimal. Optional rule and occurrence fields must be set together.
- The account/date index supports account-filtered history. The household/month/category index supports monthly budget lists. The constraint script contains EXPLAIN examples. Live index selection, cross-household tag/rule consistency and performance require separate checks.

**Offline verification.** All 46 mapped column names matched the 11 SQL table definitions. The reviewed build ran 13 tests including headless Chrome and the seven console harnesses passed separately. [OfflineApiTest](src/test/java/com/hcltraining/api/OfflineApiTest.java) blocks JDBC connections, disables test-only schema validation and checks Hibernate metadata, repository startup, authentication and Swagger rendering on a random local port. [FinanceApiTest](src/test/java/com/hcltraining/api/FinanceApiTest.java) uses real controllers and services with simulated repositories. Creation, retrieval, sorting requests and errors were checked at this boundary. No live MySQL validation, persistence, transaction rollback, SQL ordering, timing, concurrent writes or end-to-end authenticated data access has been demonstrated.
