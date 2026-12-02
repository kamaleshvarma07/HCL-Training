# AI Integration (Core Java)

The TOC covers AI-generated Java boilerplate and critical review of OOP code. Compare a vague prompt with a specific prompt. Review encapsulation, collection choice, equality and hashing, null handling, and exception paths.

The standalone drill preserves three Codex drafts under `generated`. The corrected model uses immutable ID-based identity. The service uses an insertion-ordered ID index and returns detached snapshots.

From this folder create `out`, run `javac -Xlint:all -d out src/*.java`, then run `java -cp out StudentReview`. See the [actual run](Run-Output.txt), [verification](Verification-Results.md), and [review table](Prompt-Review.md).

- Deliverables present: review table, generated drafts, corrected code, and [project AI usage](../../Project/Personal-Expense-Budget-Tracker/AI-USAGE.md).
- PEBT added a category identity and repository use, [transaction CSV import and spending insights](../../Project/Personal-Expense-Budget-Tracker/docs/Transaction-Csv.md).
- Done When: at least five draft issues were corrected and checked. Exact Copilot activity is pending. Codex produced the drafts in this session.
- Expected commit `day-11: ai-integration-core-java`.
