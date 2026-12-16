# Day 25 — Spring Core Concepts

The [local workbook](<../../Project-Docs/PROJECT LIST & RUBRICS (2).xlsx>) covers Spring Core in TOC row 44 and sets the exercise in Daily Plan row 26.

- **Daily hands-on task** — “Notification Lab: interface NotificationSender with Email and SMS implementations; inject via constructor, choose with @Qualifier and @Primary; log bean lifecycle; show singleton vs prototype with identity hash codes.”
- **Deliverable** — “NotificationLab project”
- **Done when** — “Constructor injection only; scopes demonstrated”

This standalone Maven lab simulates delivery by returning text for the console. It uses Spring Context 6.2.15 without Spring Boot. The separate capstone planning task is outside this lab.

## Run the lab

Start in the repository root in PowerShell. The first build needs access to Maven Central for dependencies and plugins.

```powershell
pwd
git status --short
java -version
mvn -version
cd Daily-Tasks/Day-25
mvn clean compile
mvn test
mvn package
mvn exec:java
```

| Command | Purpose and observed result with Java 21.0.12.1 and Maven 3.9.16 |
| --- | --- |
| `mvn clean compile` | Cleared previous build output and compiled five Java files. The first download was blocked by the sandbox. The retry with network access succeeded. |
| `mvn test` | Two JUnit tests passed with zero failures, errors or skips. Each test opens and closes its own Spring context, so the lifecycle messages repeat. |
| `mvn package` | Both tests passed again. Maven created `target/notification-lab-1.0.0.jar`. |
| `mvn exec:java` | Ran the configured main class with its dependencies and exited successfully. Use this command because the JAR does not bundle Spring. |

## Project structure and wiring

```text
Day-25/
├── README.md
├── pom.xml
└── src/
    ├── main/java/com/hcltraining/notification/
    │   ├── NotificationLab.java
    │   ├── NotificationSender.java
    │   ├── EmailSender.java
    │   ├── SmsSender.java
    │   └── NotificationService.java
    └── test/java/com/hcltraining/notification/
        └── NotificationLabTest.java
```

1. **NotificationLab** opens an `AnnotationConfigApplicationContext`, the Spring IoC container. Its `@Configuration` and `@ComponentScan` tell Spring to scan the package containing `NotificationService`. Spring creates the beans and supplies their dependencies.
2. **NotificationSender** defines `send(String message)`. **EmailSender** and **SmsSender** implement it. Both are discoverable through `@Component`.
3. **NotificationService** uses `@Service`, a specialized component annotation. Its only constructor requires two senders. Spring selects `@Primary` Email for the unqualified parameter. For the other parameter, `@Qualifier("sms")` narrows the candidates to the bean named by `@Component("sms")`. The service stores both dependencies in final fields. No setters or field injection are needed.
4. **NotificationLabTest** checks the messages routed through both constructor parameters and compares the actual bean references with `assertSame` and `assertNotSame`.

## Expected console output

These application lines came from the verified run. Identity hash codes can change on each run.

```text
Constructor | Both senders injected
@PostConstruct | Notification service ready
Default | Email | Your registration is confirmed.
Urgent | SMS | Class starts in five minutes.
Email singleton | IDs 1906772769 and 1906772769 | same instance = true
SMS prototype | IDs 727766106 and 1320336209 | same instance = false
@PreDestroy | Notification service closing
```

Spring creates the singleton service during context startup, resolving both constructor arguments first. It calls `@PostConstruct` after injection and before the service is used. The try-with-resources block closes the context and triggers `@PreDestroy` on the service.

Email uses the default singleton scope, so both lookups return the same bean in this context. SMS uses `@Scope("prototype")`, so each lookup creates a new instance. The singleton service keeps the SMS instance it received at construction. Calling its method again does not request another bean. Spring leaves prototype cleanup to the caller.

The demo prints `System.identityHashCode` for visibility and checks `first == second` for identity. Different objects can occasionally share a hash code, so the boolean is the reliable check.
