# Assignment 10 — SOLID and design patterns

Use JDK 21 and Maven 3.9. From this directory in PowerShell run

```powershell
mvn clean test
mvn verify
java -cp "target/classes;$HOME/.m2/repository/com/h2database/h2/2.3.232/h2-2.3.232.jar" demo.Demo
```

Demo creates a temporary H2 database and runs both registration paths.
Email delivery is simulated on the console using reserved .invalid addresses.
The validator intentionally accepts only lowercase letters at example.invalid.
The database disappears when the connection closes.

## Before and after

```mermaid
classDiagram
    LegacyRegistration --> Connection : inserts
    LegacyRegistration --> System : prints welcome
    class LegacyRegistration {
        register(db, email)
    }
```

LegacyRegistration has three reasons to change. A new address rule, a schema
migration and a different mail provider all require editing the same method.

```mermaid
classDiagram
    RegistrationService --> AddressValidator
    RegistrationService --> MemberRepository
    RegistrationService --> Mailer
    JdbcMembers ..|> MemberRepository
    class MemberRepository {
        <<interface>>
        save(email)
    }
    class Mailer {
        <<interface>>
        welcome(email)
    }
```

RegistrationService now owns the order of operations. Its record constructor
receives the validator and two interfaces. Demo chooses JDBC and a console
lambda. Tests substitute a list for delivery. This dependency direction keeps
SQL and output formatting outside the workflow. A duplicate insert stops
delivery. A mail failure after the insert would leave the member saved.

## Strategy

```mermaid
classDiagram
    Pricing --> Discount
    TenPercent ..|> Discount
    FixedCoupon ..|> Discount
    class Discount {
        <<interface>>
        savings(int cents) int
    }
```

Pricing accepts either rule through its constructor. On 2,000 cents,
TenPercent leaves 1,800 and FixedCoupon leaves 1,500. Percentage savings
round down to whole cents. The coupon caps savings at the price.

## When patterns help

| Pattern | Practical use |
| --- | --- |
| Factory | Select a coupon or percentage rule from a campaign code when several callers share that choice. |
| Adapter | Implement Mailer by translating welcome calls into a provider SDK's message format. |
| Repository | JdbcMembers hides the insert statement behind save so callers need no schema details. |
| Builder | Assemble an email with optional attachments, reply address and template settings when constructor arguments become hard to distinguish. |

A builder for the current single address would add a type and extra calls
without simplifying construction. A factory for every class would scatter
wiring and make it harder to follow Demo. Add these when the variation exists.

Codex assisted with implementation, diagrams and tests. [Maven evidence](evidence.txt)
covers both builds. JUnit 5 checks persistence, duplicate handling, invalid
addresses, coupon boundaries, rounding and negative prices.
