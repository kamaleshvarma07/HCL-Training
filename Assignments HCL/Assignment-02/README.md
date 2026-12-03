# Assignment 2 — Modern Java (8–21)

## Problem statement

Use Streams to compute the number of passed students, highest mark, and average mark. Search for a student by ID with Optional. Use a text block to build a report and a switch expression to map marks to grades.

## Approach

An immutable record validates the same fixture. Separate pipelines compute the passing count and the highest and average marks across all students. ID lookup returns Optional. The report gives empty highest and average as N/A and formats decimal output with Locale.ROOT.

Grades are exercise assumptions: 90–100 A+, 80–89 A, 70–79 B, 60–69 C, 50–59 D, and 0–49 F. The independent fixture calculation gave 628 total points, seven passes, a maximum of 100 and a mean of 62.80.

## Build and run

Use JDK 21 and Maven. Open this assignment directory and run:

```powershell
mvn clean compile
mvn test
mvn package
java -jar target/assignment-02-1.0.0.jar
```

- `pom.xml` defines this standalone build. The compiler targets Java 21 and uses UTF-8. Surefire runs the test-scoped JUnit Jupiter suite, and the JAR plugin sets the manifest entry point.
- `src/main/java/com/hcltraining/assignment2/` contains `Student.java` and the runnable `Assignment02.java`.
- `src/test/java/com/hcltraining/assignment2/` contains `Assignment02Test.java`.
- `target/` contains generated output, including the JAR and Surefire reports under `target/surefire-reports/`.

Surefire ran 21 JUnit test invocations with zero failures, errors, or skips. These came from 10 test methods, including one parameterized method with 12 grade-boundary cases. The suite preserves all 32 checks from the original harness. See the [captured Maven, Surefire, and JAR output](Run-Output.txt).


Student details, if required by the instructor: [complete before submission]. Personal reflection: pending student completion.
