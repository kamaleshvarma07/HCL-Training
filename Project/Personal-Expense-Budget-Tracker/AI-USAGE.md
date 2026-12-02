# AI usage

## Day 11 · Codex prompt comparison

- Tool and prompt. Codex, “Generate a Java Student POJO.”
- Result and issues. The preserved draft had mutable identity, accepted invalid fields, and used object identity equality. The specific-prompt draft supplied validation and ID identity.
- Correction and check. The corrected implementation enforces positive immutable identity and validated names. The [review table](../../Daily-Tasks/Day-11/Prompt-Review.md) and run record show the checks.

## Day 11 · Codex service review

- Tool and prompt. Codex, “Generate a Java StudentService to add students, find them by ID, and list them.”
- Result and issues. The first pass exposed its list, accepted nulls and duplicates, and used linear required lookup with a null sentinel.
- Correction and check. Index by ID, reject invalid additions, and return detached snapshots. StudentReview passed the corresponding checks.

## Day 11 · Codex category identity and repository

- Tool and prompt. Codex, “Generate one additional meaningful entity and its repository using AI,” from the training brief.
- Result and issues. Categories already existed as transaction and budget strings. A second independent mutable category store would add competing identities. Category labels also differ in casing and surrounding whitespace.
- Correction and check. Category is an immutable normalized identity. The expense report uses the existing generic repository to index category keys within the report. ImportInsightsHarness checked canonical category totals alongside import and multi-month results. The existing budget harness checked case-insensitive thresholds.
