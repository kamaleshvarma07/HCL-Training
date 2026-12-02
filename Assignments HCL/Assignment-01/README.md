# Assignment 1 — Student Functional Interfaces

## Problem statement

Create a Student class or record with student ID, name, and marks. Store at least ten students in a collection. Use a Predicate to filter marks of 50 or above, a Function to turn each student into a display string, and a Consumer to print it.

## Approach

An immutable record validates ID, name, and marks. A List holds ten fictional students. The program prints the full list, then calls the same display function and printer for any student who passes the predicate.

The functional interfaces are called through test(), apply(), and accept().

## Files and execution

- `src/Student.java` contains the model and fictional fixture.
- `src/Assignment01.java` contains the exercise and runnable demonstration.
- `src/Assignment01Test.java` contains explicit checks that throw AssertionError on failure.

From this directory, run with Java 21:

```powershell
New-Item -ItemType Directory -Force out | Out-Null
javac -Xlint:all -d out src/Student.java src/Assignment01.java src/Assignment01Test.java
java -cp out Assignment01
java -cp out Assignment01Test
```

Compilation emitted no warnings. The compiler, demo, and test program each exited 0. All 15 checks passed. They cover the fixture, display, captured consumer output, empty input, inclusive boundary, and invalid records. See the [actual output](Run-Output.txt).

Student details, if required by the instructor: [complete before submission]. Personal reflection: pending student completion.
