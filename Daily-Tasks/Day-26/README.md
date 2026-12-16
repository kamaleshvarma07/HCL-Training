# Day 26 — Spring Boot Fundamentals

The [local workbook](<../../Project-Docs/PROJECT LIST & RUBRICS (2).xlsx>) introduces Spring Boot in TOC row 45 and specifies this exercise in Daily Plan row 27.

- **Daily hands-on task** — “Create a Spring Boot app with web + actuator starters; externalise 3 settings with @ConfigurationProperties; switch values with dev and prod profiles; view auto-configuration report (--debug).”
- **Done when** — “App starts in dev and prod profiles”

This standalone exercise leaves the domain service project task and the workbook's “Service skeleton pushed” deliverable outside scope. No push was performed.

## Project structure

```text
Day-26/
├── README.md
├── pom.xml
└── src/
    ├── main/java/com/hcltraining/bootlab/
    │   ├── BootLabApplication.java
    │   ├── config/LabSettings.java
    │   └── info/LabInfoContributor.java
    ├── main/resources/
    │   ├── application.yml
    │   ├── application-dev.yml
    │   └── application-prod.yml
    └── test/java/com/hcltraining/bootlab/BootLabTest.java
```

[The Maven build](pom.xml) uses Java 21 and Spring Boot 3.5.12. The Web starter brings Spring MVC and embedded Tomcat. The Actuator starter provides application health and information endpoints. The Test starter supplies JUnit and HTTP testing support. The Spring Boot Maven plugin runs the application and packages its dependencies in an executable JAR.

## Follow one setting from YAML to HTTP

1. `BootLabApplication` uses `@SpringBootApplication` to enable configuration, component scanning and auto-configuration. `@EnableConfigurationProperties` registers the `LabSettings` record.
2. [application.yml](src/main/resources/application.yml) selects dev when no active profile is given. It binds the server to 127.0.0.1 on port 8080, exposes health and info over HTTP and hides health details.
3. Spring loads the selected profile's YAML. With `@ConfigurationProperties("lab")`, the key `lab.page-size` becomes the integer `pageSize`. The same compiled code reads different values without editing Java.
4. Spring injects the record into `LabInfoContributor`. It explicitly publishes three display preferences at `/actuator/info`. This lab displays preferences only. It has no UI, database or custom REST controller.

| Setting | [dev](src/main/resources/application-dev.yml) | [prod](src/main/resources/application-prod.yml) |
| --- | --- | --- |
| `lab.banner` | Development preview | Welcome |
| `lab.page-size` | 5 | 20 |
| `lab.show-tips` | true | false |

## Build and run in PowerShell

Start at the repository root. The first build requires access to Maven Central. Keep port 8080 free and run only one profile at a time.

```powershell
pwd
git status --short
java -version
mvn -version
cd Daily-Tasks/Day-26
mvn clean compile
mvn test
mvn package
```

**Terminal 1 — development.** Run the default profile and wait for `Started BootLabApplication`.

```powershell
mvn spring-boot:run
```

To select dev explicitly on a separate run, use `mvn spring-boot:run "-Dspring-boot.run.profiles=dev"`.

**Terminal 2 — repeat these checks for each profile.** Use curl.exe to avoid the Windows PowerShell curl alias. The -i option includes the HTTP status and headers.

```powershell
curl.exe -i -sS http://127.0.0.1:8080/actuator/health
curl.exe -i -sS http://127.0.0.1:8080/actuator/info
```

**Terminal 1 — production and debug report.** Stop dev with Ctrl+C and confirm Y if prompted. Start prod, wait for startup and repeat the Terminal 2 checks.

```powershell
mvn spring-boot:run "-Dspring-boot.run.profiles=prod" "-Dspring-boot.run.arguments=--debug --logging.file.name=target/prod.log"
```

Stop prod with Ctrl+C. From Day-26, inspect the log before the next clean build removes it.

```powershell
Select-String -Path target/prod.log -Pattern 'CONDITIONS EVALUATION REPORT|WebMvcAutoConfiguration matched:|EmbeddedTomcat matched:|^   DataSourceAutoConfiguration:' -Context 0,2
```

A positive match means Spring found the conditions needed to apply a configuration. In this run, the servlet and Tomcat classes were present and there was no existing server factory, so Boot supplied one. Spring MVC also matched. DataSourceAutoConfiguration did not match because the Spring JDBC class EmbeddedDatabaseType was absent. This is expected for the lab. Keep debug logs local. The report is available at startup without exposing an HTTP diagnostics endpoint.

## Verification results

Verified on Windows with Java 21.0.12.1 and Maven 3.9.16. Compilation succeeded for three main classes. Both tests passed with zero failures, errors or skips. Packaging reran both tests successfully and produced `target/boot-lab-1.0.0.jar`.

| Run | Health response | Info response |
| --- | --- | --- |
| Default dev | HTTP 200 `{"status":"UP"}` | HTTP 200 `{"lab":{"banner":"Development preview","showTips":true,"pageSize":5}}` |
| Explicit prod | HTTP 200 `{"status":"UP"}` | HTTP 200 `{"lab":{"pageSize":20,"showTips":false,"banner":"Welcome"}}` |

The parameterized test explicitly starts each profile on a random loopback port. It checks both JSON responses and HTTP 404 for `/actuator/env`, `/actuator/configprops` and `/actuator/conditions`. Both manual runs were stopped and port 8080 was free afterward. The prod profile demonstrates configuration switching locally. It does not provide authentication or deployment infrastructure.
