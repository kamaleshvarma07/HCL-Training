# PEBT progress

## Day 10 · Memory Management

Completed the [memory review and stack/heap diagram](Memory-Review.md) for transaction processing. No application-source change was needed. Personal explanation is pending.

## Day 11 · AI Integration (Core Java)

Added [transaction CSV import and spending insights](Transaction-Csv.md) to menu options 7 and 8. Import stages rows, IDs, and balances before publishing changes. Insights use exact monthly income and expense totals and category splits.

Three existing behaviors directly affected these features. Transaction category and date now reject absent values because reports group by those fields. Editing an imported transaction preserves its date so an amount or description edit cannot move it into a different reporting month. Recurring rule IDs now advance after insertion because duplicate IDs overwrote earlier rules and prevented complete report data. The multi-rule harness checks both rules survive and apply only once.

## Day 12 · Assessment 1

Verified both required console flows in the [scripted demo](Day-12-Demo-Output.txt). The [readiness matrix](Assessment-1-Readiness.md) maps evidence to all nine criteria.

The approved local annotated tag `v1.0-core-java` now points to Day 12 commit `12d2816691e808c6f4ab9dc96b453962d9af5479`. The timed assessment and trainer grading remain pending.

## Day 13 · Functional Programming

Moved the threshold contract and evaluator into the service package so FinanceService can call them. Two lambda strategies now drive the active menu alerts. The original concrete strategy examples still compile against the packaged interface.

## Day 14 · Streams API

Report aggregation now uses grouping, partitioning, reducing, and unmodifiable list collectors. Category remains the normalized identity. The collector groups by its key directly, which removes the temporary repository previously created on every category report. The generic repositories continue to store finance entities.

## Day 15 · Optional & Date/Time

Exposed optional account and transaction finds and retained required getters with meaningful exceptions for existing callers. Budget lookup and console input represent absent values explicitly. EOF exits cleanly without committing an incomplete action. Date inputs stay in LocalDate or YearMonth, and transactions group by their business month rather than a converted instant.
