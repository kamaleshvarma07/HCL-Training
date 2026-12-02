# Assignment 2 — Modern Java (8–21)

## Problem statement

Use Streams to compute the number of passed students, highest mark, and average mark. Search for a student by ID with Optional. Use a text block to build a report and a switch expression to map marks to grades.

## Approach

An immutable record validates the same fixture. Separate pipelines compute the passing count and the highest and average marks across all students. ID lookup returns Optional. The report gives empty highest and average as N/A and formats decimal output with Locale.ROOT.

Grades are exercise assumptions: 90–100 A+, 80–89 A, 70–79 B, 60–69 C, 50–59 D, and 0–49 F. The independent fixture calculation gave 628 total points, seven passes, a maximum of 100 and a mean of 62.80.

## Files and execution

- `src/Student.java` contains the model and fictional fixture.
- `src/Assignment02.java` contains the exercise and runnable demonstration.
- `src/Assignment02Test.java` contains explicit checks that throw AssertionError on failure.

From this directory, run with Java 21:

```powershell
New-Item -ItemType Directory -Force out | Out-Null
javac -Xlint:all -d out src/Student.java src/Assignment02.java src/Assignment02Test.java
java -cp out Assignment02
java -cp out Assignment02Test
```

Compilation emitted no warnings. The compiler, demo, and test program each exited 0. All 32 checks passed. They cover statistics, lookup, empty input, all grade boundaries, invalid grades and records, and report content under a German default locale. See the [actual output](Run-Output.txt).

Student details, if required by the instructor: [complete before submission]. Personal reflection: pending student completion.
