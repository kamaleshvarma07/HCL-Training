# Verification results

The first standalone run exited 1 because the assertion chose a customer whose orders were all pending. The corrected assertion checks a customer with paid orders. The lint compile and rerun exited 0 with no warnings. The captured run reports 800 paid and 200 pending orders, an average of 2.922 item entries, and a matching mapping checksum. Sequential took 51.431 ms and parallel took 8.710 ms in this run.

PEBT's clean build and five harnesses exited 0. The budget and spending report lines matched the pre-refactor capture exactly. See the [project verification log](../../Project/Personal-Expense-Budget-Tracker/docs/Verification-Results.md).
