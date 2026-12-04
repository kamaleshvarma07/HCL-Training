# Assignment 3 — Student Record Application

This Java 21 console application lists three fictional student records. Each row contains a student ID, name, and mark. The feature branch adds an ID search and demonstrates both a match and a missing record.

From this directory, run:

```powershell
javac --release 21 -d out src/Student.java src/Main.java
java -cp out Main
```

[Git workflow and history](Git-Workflow-Evidence.md) · [Merge conflict resolution](Merge-Conflict-Resolution.md) · [Terminal transcript](Git-Commands-Output.txt)

## Sample output

```text
Student Roster and Marks
101 | Avery | 86
102 | Blake | 72
103 | Casey | 49
Search 102: 102 | Blake | 72
Search 999: No student found
```
