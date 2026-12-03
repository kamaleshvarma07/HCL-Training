# Assignment 1 — Student Functional Interfaces

## Problem statement

Create a Student class or record with student ID, name, and marks. Store at least ten students in a collection. Use a Predicate to filter marks of 50 or above, a Function to turn each student into a display string, and a Consumer to print it.

## Approach

An immutable record validates ID, name, and marks. A List holds ten fictional students. The program prints the full list, then calls the same display function and printer for any student who passes the predicate.

The functional interfaces are called through test(), apply(), and accept().

## Build and run

Use JDK 21 and Maven. Open this assignment directory and run:

```powershell
mvn clean compile
mvn test
mvn package
java -jar target/assignment-01-1.0.0.jar
```

- `pom.xml` defines this standalone build. The compiler targets Java 21 and uses UTF-8. Surefire runs the test-scoped JUnit Jupiter suite, and the JAR plugin sets the manifest entry point.
- `src/main/java/com/hcltraining/assignment1/` contains `Student.java` and the runnable `Assignment01.java`.
- `src/test/java/com/hcltraining/assignment1/` contains `Assignment01Test.java`.
- `target/` contains generated output, including the JAR and Surefire reports under `target/surefire-reports/`.

Surefire ran 9 JUnit tests with zero failures, errors, or skips. The suite preserves all 15 checks from the original harness. See the [captured Maven, Surefire, and JAR output](Run-Output.txt).


Student details, if required by the instructor: [complete before submission]. Personal reflection: pending student completion.
