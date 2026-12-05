# Assignment 4 — Maven, IDE, and Debugging

## Submission Information

| Field | Details |
| --- | --- |
| Assignment Number | 4 |
| Assignment Title | Maven, IDE, and Debugging |
| Student Name | KAMALESH VARMA V G |

**Problem statement.** Build a standalone Student Marks Analyzer with Maven, add one external dependency, and run the compile, test, and package phases. Diagnose a logical defect with a breakpoint and analyze a stack trace. The official requirements appear on pages 2–3 of the question paper.

**Approach.** Use the standard Maven project structure with Java 21 and JUnit Jupiter. Step over the faulty division in VS Code and inspect the local variables. Trace the parsing exception to the first application frame. [Breakpoint screenshot](Debugging-Evidence/Average-Bug-Breakpoint.png) · [Debugging report](Debugging-Report.md)

**Implementation summary.** The program validates marks, displays pass status, and calculates the total and average across all students. The debugging demo shows how dividing 180 by the two passing students produces 90.0. Dividing by all three students gives 60.0. A separate demo reproduces and handles a `NumberFormatException` for nonnumeric input.

**Test evidence.** The recorded Maven compile, test, and package phases succeeded. All 10 JUnit tests passed, covering average calculations, boundary marks, and invalid inputs. The packaged JAR reported a total of 180 and an average of 60.00. [Maven build output](Maven-Build-Output.txt) · [Program output](Run-Output.txt)

**Learning reflection.** A program can compile and run while returning the wrong result. Inspecting the operands at a breakpoint exposed the denominator error, and a regression test checks the corrected calculation. The first application frame in the stack trace identified the parsing statement to investigate.

## Build and run

Open PowerShell in this directory with JDK 21 and Maven installed.

```powershell
mvn -B clean compile
mvn -B test
mvn -B package
java -jar target/assignment-04-1.0.0.jar
```

The program displays each student's ID, name, mark, and pass status, then prints a total of 180 and an average of 60.00 for the three sample records. [See the run evidence.](Run-Output.txt)

## How the code fits together

| Class | Responsibility |
| --- | --- |
| `Student` | The record constructor creates a student and rejects blank or missing IDs and names and marks outside 0–100. The generated `id()`, `name()`, and `marks()` methods expose the values. `isPassing()` applies the threshold of 50. |
| `MarksAnalyzer` | `totalMarks()` adds every mark using a `long` accumulator. `averageMarks()` divides by the number of records using floating-point arithmetic, or returns an empty `OptionalDouble` for an empty list. |
| `Main` | `main()` creates three sample records, prints each row, and asks the analyzer for the total and average. It displays `N/A` if the average is absent. |
| `AverageBugDemo` | Its separate `main()` reproduces the wrong denominator and calls the corrected analyzer with the same data. |
| `StackTraceDemo` | Its separate `main()` reproduces an uncaught parsing exception in `fail` mode and demonstrates safe handling in `safe` mode. |
| `MarksAnalyzerTest` | Ten JUnit tests compare calculated values and exercise the record validation and pass threshold. The `student()` helper supplies a sample ID and name so each test can focus on the marks. |

Maven looks for application code under `src/main/java` and tests under `src/test/java`. Both use the package `com.hcltraining.assignment4`. Build output goes into `target/`. The debugger transcript and VS Code instructions are in [Debugging-Evidence](Debugging-Evidence/README.md).

## What Maven does

The `pom.xml` identifies the project and configures Java 21, dependencies, test execution, and the JAR entry point. Maven gives everyone the same build commands and standard paths. It resolves project dependencies, build plugins, their transitive dependencies, and Maven metadata from configured repositories as needed. It normally caches these in `%USERPROFILE%\.m2\repository` on Windows and reuses them on later builds.

JUnit Jupiter is the sole declared project dependency. It supplies `@Test`, assertions, and the test engine. It has test scope, so the console application can run with just the JDK. Surefire discovers and runs the tests and writes reports under `target/surefire-reports`. The JAR plugin writes `Main` into the manifest as the entry point.

| Command | What it does |
| --- | --- |
| `mvn -B clean compile` | Runs `clean` to remove previous outputs, then runs the default lifecycle through `compile` to create application class files. |
| `mvn -B test` | Runs through the `test` phase, which includes compiling the application and test sources and executing the tests. |
| `mvn -B package` | Runs the earlier phases, including tests, and bundles the application into an executable JAR. |

`-B` runs Maven in batch mode. [See the captured build and test output.](Maven-Build-Output.txt)

## Scope and learning reflection

The program uses sample records defined in `Main`. To try other records, edit the list and rebuild. It treats each student as one equally weighted whole-number mark. The project uses a 0–100 range and a pass threshold of 50.

For an evaluator walkthrough, run the JAR and explain how `main()` sends the same list to the total and average methods. Then stop at the faulty division and compare the two counts. The mixed-marks regression test uses the same marks as the demo, so it would catch a return to the faulty denominator. The fractional-average test also catches integer truncation. Use the first application frame in the stack trace to locate the parsing error.

The exercise shows how a program can compile and run while returning an incorrect value. A breakpoint reveals the operands used at runtime, and a regression test checks the corrected result on subsequent builds. The stack trace exercise shows how to connect an exception to the application statement that triggered it.

AI assistance drafted the implementation, tests, and documentation and ran the recorded command-line checks. The VS Code debugging evidence is complete. [See the breakpoint screenshot.](Debugging-Evidence/Average-Bug-Breakpoint.png)
