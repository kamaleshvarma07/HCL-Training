# Draft PR - Day 35 Books service consolidation

## Summary

Consolidate the standalone Books API under Daily-Tasks/Day-35. Move persistence
and transaction boundaries into services, separate DTOs, correct size errors
and document loan responses. No changes to PEBT or previous exercises.

## Verification for reviewers

Follow [the run instructions](README.md) using a disposable MySQL database.
Maven package passed three database tests. The three Node scripts passed
48 live HTTP checks. See [review evidence](REVIEW.md) for the rollback result.

## Review requested

- Check the boundary between controllers, services and repositories.
- Reproduce the failed two-book loan and inspect both versions.
- Verify the actual Concept Mandate rows 5 and 6 when supplied.
- Confirm whether borrowed books can be deleted and whether the author list needs paging.

## Pending before official sign-off

No PR has been opened. Exchange repository links with a partner, perform
both reviews, then record each real review thread URL, requested change,
fix commit, retest result and resolution confirmation. No partner feedback
or approval has been received in this exercise. See [status](CHECKLIST.md).
