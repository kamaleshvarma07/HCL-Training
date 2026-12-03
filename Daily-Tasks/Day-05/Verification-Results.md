# Day 5 verification results

- Command: `javac -Xlint:all -d out src\*.java` (run from `Daily-Tasks/Day-05`) — **PASS**, exit code 0. The compiler emitted no warnings or errors.
- Command: `java -cp out Main` — **PASS**, exit code 0. It demonstrated Card, UPI, and Cash payments, the overloaded `pay` call with reference `ORDER-1001`, and a simulated UPI refund. The actual standard output is captured in `Run-Output.txt`.
- The existing root `.gitignore` rule `*.class` matches the generated classes in `out/`; compiled output is retained locally and excluded from Git.
- Source files were restored byte-for-byte in content from the existing `day-5-base` exercise commit; no implementation changes were made.
