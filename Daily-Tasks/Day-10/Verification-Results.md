# Verification results

`javac -Xlint:all -d out MemoryLab.java` exited 0 without warnings after the sandbox denied class output on the initial attempt. All six JVM invocations exited 0 and are recorded in [Run-Output.txt](Run-Output.txt). Stack and heap errors were the expected caught outcomes. The first stack launch produced a result but the runner failed to read its exit code. A retry retained the process handle and recorded all six codes.

PEBT build and regression results are in the [project verification log](../../Project/Personal-Expense-Budget-Tracker/docs/Verification-Results.md).
