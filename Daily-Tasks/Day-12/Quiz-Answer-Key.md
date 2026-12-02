# Core Java warm-up answer key

1. The JDK provides development tools. The JVM executes class bytecode, and javap disassembles classes. A compatible JVM can run the same bytecode on different platforms.
2. Use a long accumulator from the first addition and divide by a double operand for a fractional result. Casting a wrapped int afterwards cannot restore the lost value.
3. The body runs at least once. Break exits the relevant loop and continue advances to its next iteration or condition.
4. Clean removes build output. Package compiles and assembles the artifact. A profile can supply properties such as environment. Invoke a plain Java harness explicitly on the compiled main and test classpath.
5. Encapsulation keeps state changes behind validations. Constructor chaining shares setup. Equal objects must have the same hash code.
6. Overload selection uses signatures at compile time. Overrides dispatch according to the runtime object. Repository interfaces allow different storage implementations with the same contract.
7. Checked exceptions must be handled or declared. Unchecked exceptions can propagate without a throws clause. Preserve a cause by passing it to the wrapper constructor. Try-with-resources closes the reader automatically.
8. ArrayList preserves ledger order. A Set prevents ID reuse. ArrayDeque processes pending work FIFO. A Map gives direct ID lookup.
9. T is the entity type and ID is its key type. A bound such as T extends Number allows numeric methods. An extends wildcard is suitable for reading values and a super wildcard for writing them.
10. Recursion consumes stack frames, reachable arrays cannot be reclaimed, and Integer reference identity depends on caching and allocation. Equals compares the numeric value.
11. Return an immutable snapshot, reject duplicate IDs, and make missing lookup explicit through the API contract. Verify the snapshot cannot mutate storage, duplicate add preserves the original, and missing lookup yields the intended failure.
12. Syntactically valid expenses can still overdraw. Reject malformed data or failed replay and preserve the ledger, balances, queue, and generated IDs.
