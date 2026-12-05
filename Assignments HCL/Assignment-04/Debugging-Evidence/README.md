# VS Code debugging evidence

The VS Code debugging evidence is complete. The screenshot shows the breakpoint on line 23 and execution paused on line 24, with the faulty average and its operands visible in Variables. [See the VS Code breakpoint screenshot.](Average-Bug-Breakpoint.png) [The JDK debugger transcript](Jdb-Output.txt) records a separate real breakpoint session.

1. In VS Code, use **File → Open Folder** and choose this Assignment 4 folder. Ensure the Extension Pack for Java is enabled and the project uses JDK 21. Wait for the Maven project to finish importing.
2. Open [AverageBugDemo.java](../src/main/java/com/hcltraining/assignment4/AverageBugDemo.java) and click the gutter at line 23, on `double incorrectAverage = (double) totalMarks / passingCount;`. A red breakpoint should appear.
3. Select **Debug** above the `main` method in that file. The process should pause on line 23 before evaluating the division.
4. Open **Run and Debug → Variables** and inspect the local values `totalMarks = 180`, `studentCount = 3`, and `passingCount = 2`.
5. Press **F10** (Step Over) once. The highlighted line should move to line 24. In Variables, inspect `incorrectAverage = 90.0` along with the three counts. If needed, add these variable names to **Watch**.
6. Capture a screenshot showing the faulty expression and the Variables or Watch view at this pause. In Windows, press **Win+Shift+S** and save the capture as `Average-Bug-Breakpoint.png` in this directory.
7. Press **F5** to continue. The console should show an expected average of 60.00, a faulty average of 90.00, and a corrected average of 60.00.
