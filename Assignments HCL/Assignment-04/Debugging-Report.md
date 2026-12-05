# Assignment 4 debugging report

## Logical defect

The average should use all three marks: 80, 60, and 40. At [AverageBugDemo.java line 23](src/main/java/com/hcltraining/assignment4/AverageBugDemo.java#L23), the faulty expression divides `(double) totalMarks` by `passingCount`. The total includes the failing student's 40 marks, while the denominator counts only the two passing students.

| Calculation | Division | Result |
| --- | --- | --- |
| Expected by hand | 180 ÷ 3 | 60.00 |
| Faulty demo, observed | 180 ÷ 2 | 90.00 |
| Corrected analyzer, observed | 180 ÷ 3 | 60.00 |

The correction in [MarksAnalyzer.java](src/main/java/com/hcltraining/assignment4/MarksAnalyzer.java) divides `(double) total` by `students.size()` for a nonempty list. The cast preserves fractional results, and an empty list produces no average.

The JDK debugger hit line 23. Inspection showed `totalMarks = 180`, `studentCount = 3`, and `passingCount = 2`. After stepping over the division, `incorrectAverage = 90.0`. This transcript was captured from a live JDK debugger session. [See the JDB transcript.](Debugging-Evidence/Jdb-Output.txt)

The VS Code debugging evidence is complete. The screenshot shows the breakpoint on line 23 and execution paused on line 24 after stepping over the division. The Variables panel shows `totalMarks = 180`, `studentCount = 3`, `passingCount = 2`, and `incorrectAverage = 90.0`. The recorded run confirms the corrected average of `60.0`. [See the VS Code breakpoint screenshot.](Debugging-Evidence/Average-Bug-Breakpoint.png)

## Stack trace

Running `StackTraceDemo fail eighty` produced a real `java.lang.NumberFormatException` and exited with code 1. This exception means the input could not be parsed as the requested number type. Read down from the JDK frames to the first frame in the application's package, `StackTraceDemo.main(StackTraceDemo.java:12)`. That line calls `Integer.parseInt(input)` with the word `"eighty"`.

For the next debugging step, break at [line 12](src/main/java/com/hcltraining/assignment4/StackTraceDemo.java#L12), launch with arguments `fail eighty`, and inspect `input` before stepping into or over the parser. The safe path catches `NumberFormatException` and asks for a whole number. For a numeric value, the `Student` constructor validates the range. The captured runs show safe rejection of both `eighty` and `101`, and acceptance of `80`. [See the complete trace and outputs.](Run-Output.txt)

## Verification

Java 21.0.12.1 and Maven 3.9.16 completed `clean compile`, `test`, and `package`. Both test invocations ran 10 JUnit tests with zero failures, errors, or skips. The executable JAR displayed the expected sample results. [See the Maven log.](Maven-Build-Output.txt)

The regression tests assert 60.00 for mixed marks and 20.00 for a group with no passing students. The remaining tests cover fractional and single-student averages, an empty or null collection, the 49/50 pass boundary, the 0/100 range boundaries, and invalid marks or student details.
