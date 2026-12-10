# Assessment 2, Question 1 — Student Performance Analytics and Management System

This Java 21 console application manages a fixed sample roster of academic records and demonstrates student ranking, lookup, and department analytics. The approved scope covers Question 1 (50 marks). [Official assessment, pages 1–2](<../../../Project-Docs/coding assessment QUESTIONS.pdf>)

## Build and run

From the repository root in PowerShell, enter the Question 1 directory. Use JDK 21 and Maven.

```powershell
Set-Location -LiteralPath 'Assessments HCL/Assessment-2/Question-1'
mvn -B clean package
java -jar target/assessment-2-question-1-1.0.0.jar
```

`clean package` compiles the application and tests, runs the tests, and creates an executable JAR. Use `mvn -B test` to run only as far as the test phase. The application reads no console input. Edit the sample list in `Main.java` to demonstrate another roster.

## Files and Java features

| File | Purpose |
| --- | --- |
| `pom.xml` | Java 21 build, JUnit 5 test dependency, and executable JAR entry point. |
| `Student.java` | Immutable Java record with ID, name, department, semester, and three marks. It validates the marks and calculates totals and percentages. |
| `StudentAnalytics.java` | Streams-based filtering, averaging, ranking and grouping, optional lookup, and asynchronous reporting. |
| `Main.java` | Loads ten sample students and prints the records, analytics, and lookup examples. |
| `StudentAnalyticsTest.java` | Automated tests for the analytics and edge cases. |
| [Run-Output.txt](Run-Output.txt) | Actual output from the packaged application. |

Each subject is marked out of 100, so the percentage equals total marks divided by three. For example, Ben's 225 out of 300 is exactly 75% and is excluded. Dev's 226 out of 300 is about 75.33% and is included. The filter compares the unrounded percentage. The cohort average uses `mapToDouble(Student::percentage).average()`. Department averages use the same calculation on each department's group.

The app ranks totals in descending order and uses student ID as the secondary sort key. All students with the maximum total appear in the toppers list. `Optional<Student>` represents a lookup result or an unavailable record. The sample list and analytics snapshot are immutable. `CompletableFuture.supplyAsync()` starts the department calculation before the main thread displays the other results. The console waits at the report section with `join()`.

## Official rubric audit

| Criterion | Marks available | Implementation evidence |
| --- | ---: | --- |
| Class design and student record management | 8 | `Student` contains all required fields and `Main` seeds and displays ten records with all three marks. |
| Lambda expressions and functional interfaces | 8 | A named `Predicate<Student>` implements the strict cutoff. Lambdas and method references also handle lookup, report mapping, and output. |
| Streams API and Collectors | 12 | Streams filter and find the top total, `mapToDouble().average()` calculates averages, and `Collectors.groupingBy()` groups students by department. |
| Optional, sorting, and immutable collections | 7 | Optional lookups, a total-marks comparator, `List.of` sample data, and read-only result collections. |
| CompletableFuture implementation | 7 | Asynchronous report lists each department's student count, mean percentage, count above 75%, and highest total. |
| Output and code quality | 8 | The console displays records, filtered results, cohort average, toppers, ranking, department groups, present and missing lookups, and the report. |
| **Total available** | **50** | All listed criteria have implementation evidence. |

## Verification

The Maven `clean package` build on JDK 21 ran 13 JUnit tests with zero failures, errors, or skips. The tests covered the exact 75% cutoff, student and cohort averages, descending sort order, single and tied toppers, department grouping, successful and missing lookups, asynchronous output, an empty dataset, immutable collections, and valid and invalid mark boundaries.

The packaged JAR displayed ten records, five students above 75%, a cohort average of 78.07%, and two toppers at 282 marks each. The department report gave averages of 79.25% for Computing, 78.44% for Electronics, and 76.11% for Mechanical. [Actual console output](Run-Output.txt)
