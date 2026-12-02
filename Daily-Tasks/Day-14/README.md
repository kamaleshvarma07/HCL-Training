# Streams API

The TOC covers stream creation, intermediate and terminal operations, Collectors, and parallel streams. Intermediate operations build a lazy pipeline. A terminal operation consumes it. Parallel streams split work and combine results, with overhead for scheduling and coordination.

SalesAnalytics uses 1,000 reproducible orders. Revenue by category uses groupingBy and summingDouble for paid orders. The customer ranking merges paid totals with toMap and sorts the top three. Partitioning separates paid from pending. Basket size is the number of item entries per order, averaged across all 1,000 orders including pending. The product list joins distinct sorted product names. The program also shows reduce, count, anyMatch, and laziness.

From this directory create `out`, run `javac -Xlint:all -d out SalesAnalytics.java`, then run `java -cp out SalesAnalytics`. The timing compares a warm sequential and parallel CPU workload using the same inputs and verifies matching checksums. Timing varies with scheduling, hardware, and JVM warm-up, and parallel execution may be slower.

- Deliverables are SalesAnalytics.java and PEBT collector-based reports. PEBT groups and reduces money using BigDecimal.
- Done When requires collectors in reports and no external mutation in report streams. See [verification](Verification-Results.md) and the [captured run](Run-Output.txt).
- Expected commit `day-14: streams-api`.
