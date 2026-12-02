# PEBT progress

## Day 10 · Memory Management

Completed the [memory review and stack/heap diagram](Memory-Review.md) for transaction processing. No application-source change was needed. Personal explanation is pending.

## Day 11 · AI Integration (Core Java)

Added [transaction CSV import and spending insights](Transaction-Csv.md) to menu options 7 and 8. Import stages rows, IDs, and balances before publishing changes. Insights use exact monthly income and expense totals and category splits.

Three existing behaviors directly affected these features. Transaction category and date now reject absent values because reports group by those fields. Editing an imported transaction preserves its date so an amount or description edit cannot move it into a different reporting month. Recurring rule IDs now advance after insertion because duplicate IDs overwrote earlier rules and prevented complete report data. The multi-rule harness checks both rules survive and apply only once.

## Day 12 · Assessment 1

Verified both required console flows in the [scripted demo](Day-12-Demo-Output.txt). The [readiness matrix](Assessment-1-Readiness.md) maps evidence to all nine criteria. The user checkpoint, tag, timed assessment, and grading are pending.
