# Optional & Date/Time

The TOC covers Optional and java.time. Optional expresses the absence of a lookup result at the method boundary. The calculator uses of, ofNullable, empty, map, flatMap, orElse, orElseGet, and orElseThrow. Its plan and subscription fields have concrete types. Use a value or a documented parameter contract for required inputs.

SubscriptionCalculator treats the start date as inclusive. The expiry date is the first day outside the paid period. Grace runs from expiry up to the exclusive grace-end date. Days remaining counts whole calendar days to expiry and bottoms out at zero. Period handles calendar months, while Duration measures elapsed time. The example formats a LocalDateTime in Asia/Kolkata and converts it to UTC while preserving the instant. The standalone lookup returns Optional and throws SubscriptionNotFound when a caller requires a missing subscription.

From this directory, create `out`, run `javac -Xlint:all -d out SubscriptionCalculator.java`, then run `java -cp out SubscriptionCalculator`. See the [captured run](Run-Output.txt) and [verification](Verification-Results.md).

- Deliverable is SubscriptionCalculator.java. PEBT lookups and EOF handling use Optional, while business dates remain in java.time.
- Done When requires no null-returning methods and no java.util.Date in the Day 15 scope.
- Expected commit `day-15: optional-date-time`.
