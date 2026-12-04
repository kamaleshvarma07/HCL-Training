# Merge conflict resolution

Both conflict branches started at `462b0f0` and changed the same `TITLE` line in `src/Main.java`. Git could not choose which replacement to keep. The merge exited with code 1, and `git status --short` reported `UU src/Main.java`, meaning both branches modified the file.

```java
<<<<<<< HEAD
    private static final String TITLE = "Student Roster";
=======
    private static final String TITLE = "Student Marks Report";
>>>>>>> conflict/report-heading
```

The current branch was `conflict/roster-heading`. The incoming branch was `conflict/report-heading`. The resolution used one heading, `Student Roster and Marks`, because the program displays student names alongside marks.

After removing the markers, I staged the file with `git add src/Main.java`, checked the staged diff, and committed the merge. Commit `4098526` has parents `b91132b` and `c801ce7`. Demonstration `main` then fast-forwarded to the merge commit. The second checkout pulled that commit and compiled and ran the resolved program. The [terminal transcript](Git-Commands-Output.txt) contains the full conflicted file, graph, and runtime output.
