# Day 10 memory review

The application intentionally retains the current ledger, accounts, budgets, recurring rules, applied occurrence keys, and retired transaction IDs for the lifetime of one FinanceService. Transaction list and lookup repository share the same transaction objects. Each stores references. Retired IDs prevent reuse and occurrence keys prevent repeat application. Both sets can grow with a long session. Their growth follows current behavior and is a capacity consideration. A future persistent store could preserve both guarantees with less heap retention.

Pending transactions leave the deque and pending ID set on success or validation failure. A caller can still enqueue more work than it processes. A recurrence run constructs a temporary list of due occurrences based on the requested date range. The larger the range, the more temporary work and memory it can require. Account and transaction snapshots also allocate shallow copies. Each ledger mutation creates a temporary candidate list and recalculates the balance. This protects rollback and costs linear work per mutation. Repeated trimming, normalization, and BigDecimal arithmetic may allocate temporary objects. Console messages use small concatenations. There is no loop that builds one growing report string. The inspected static state is constants and nested type declarations. No static ledger retains a FinanceService after a session ends.

Main uses try-with-resources for the seed resource, SeedDataLoader closes its reader, and the menu closes its Scanner on normal exit or EOF. No confirmed resource leak was found on those paths. No production code change was needed for this review.

## Stack and heap during a queued transaction

```mermaid
flowchart LR
  F["Stack frame: processPendingTransactions<br/>this, next, account, candidateLedger, balance"]
  C["Stack frame: calculateBalance<br/>account, ledger, transaction, balance"]
  S["Heap: FinanceService, live ledger and ID repository"]
  A["Heap: Account and opening BigDecimal balance"]
  L["Heap: temporary candidate ArrayList and reference array"]
  T["Heap: Transaction objects shared by both lists"]
  B["Heap: BigDecimal results from ledger replay"]
  F --> S
  F --> L
  F --> A
  C --> L
  C --> A
  C --> B
  L --> T
  S --> T
```

FinanceService builds the candidate list, calls calculateBalance, then records the transaction and new balance after validation succeeds. The candidate list becomes eligible for collection when the frame unwinds and no reference to it remains. The committed ledger and repository still retain the transaction.
