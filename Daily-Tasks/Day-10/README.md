# Memory Management

The TOC covers heap versus stack, garbage collection, and common memory pitfalls. A stack frame holds method execution state and references. Objects typically live on the heap. Objects become eligible for collection once they are unreachable. Young collections typically reclaim recently allocated objects. Work involving older regions depends on the collector. Long-lived static collections, unclosed resources, repeated string concatenation, and Integer reference comparisons can all surprise callers.

## Memory Lab

From this folder, create `out` and run `javac -Xlint:all -d out MemoryLab.java`. Execute each row in a separate Java process. The captured run imposed a 15-second timeout per JVM.

| Experiment | JVM command | Expected | Observed | Draft explanation for revision |
|---|---|---|---|---|
| Stack | `java -Xss256k -cp out MemoryLab stack` and `java -Xss1m -cp out MemoryLab stack` | Larger thread stack allows deeper recursion | 2,949 and 22,560 frames before the caught error | Each recursive call needs space for a frame. Stack size, compilation and frame layout affect the limit. |
| Heap | `java -Xmx64m -cp out MemoryLab heap` | Retained allocations eventually exceed capacity | `OutOfMemoryError: Java heap space` after 31 retained 1 MiB arrays | The arrays stay reachable. G1 region allocation and runtime overhead affect usable capacity. |
| Strings | `java -Xmx128m -cp out MemoryLab strings` | Both produce identical text | 8,000 characters. Concatenation 26.129 ms and builder 1.512 ms | Each concatenation copies growing text. The builder appends into a reusable buffer. Timings vary. |
| GC | `java -Xmx32m -Xlog:gc -cp out MemoryLab gc` | Short-lived arrays trigger collection | Seven G1 young evacuation pauses, including 18 MiB to approximately 0 MiB | Only the newest array stays referenced between allocations, so most young objects can be reclaimed. |
| Integer cache | `java -Xmx32m -cp out MemoryLab integers` | Value equality holds for both pairs | 42 had matching references. 1,000 had different references on this JVM. | The cache reuses small boxes. Cache bounds vary. Use equals for value comparisons. |

- Lab table and [captured results](Run-Output.txt) complete. [PEBT memory review and diagram](../../Project/Personal-Expense-Budget-Tracker/docs/Memory-Review.md) complete.
- [Verification](Verification-Results.md) passed. Personal explanation and understanding of all five experiments remain pending.
- Expected commit `day-10: memory-management`.
