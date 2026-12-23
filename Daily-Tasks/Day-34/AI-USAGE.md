# Day 34 AI review log

## Generation evidence

GitHub Copilot CLI 1.0.129 generated the library member CRUD module from
[one prompt](evidence/prompt.txt). The [original response](evidence/copilot.md)
contains six Java blocks. The code was preserved separately from the working
files. Only text encoding and trailing whitespace were normalized. No follow-up
generation prompt was used.

The prompt requested Java classes only. The reviewer added a Spring Boot
entry point, Maven build, H2 configuration, error handling and tests. The
findings below come from inspecting the original code. Tests exercise the
corrected application. The draft was not run as a separate application.

## REST and validation checklist

| # | Original evidence and consequence | Correction | Verification |
|---|---|---|---|
| 1 | MemberRequest.name had no constraints. A whitespace-only name satisfies a non-null database column. | Require a nonblank name. | blankAndMissingFields |
| 2 | MemberRequest.email accepted missing, blank and malformed addresses. A unique column does not validate syntax. | Apply @NotBlank and @Email. | malformedEmail and blankAndMissingFields |
| 3 | Neither string had a length limit. Inputs beyond the default 255-character column capacity could fail during persistence. | Apply @Size(max = 255) to both fields. | columnLimits exercises an oversized name. |
| 4 | POST and PUT accepted @RequestBody without @Valid. DTO constraints alone would never run at either boundary. | Trigger validation on both endpoints and return 400 with the fields to correct. | invalidReplacementLeavesRecordUnchanged and the POST tests |
| 5 | The email column was unique, but save failures had no conflict mapping. A duplicate could surface as a server error. | Keep database uniqueness and map integrity conflicts to 409 without exposing SQL. | duplicateCreateAndUpdateReturnConflict checks both writes and saved state. |
| 6 | MemberService.getAllMembers used unrestricted findAll(), materializing the whole table. | Pass a bounded PageRequest sorted by ID and reject invalid page ranges. | boundedPagesInIdOrder |
| 7 | updateMember and deleteMember called findMember and then wrote through separate repository calls without a shared service transaction. | Apply @Transactional to the service with read-only overrides for reads. This gives each write one transaction boundary. | Service annotation review and failed replacement state checks. These do not simulate concurrent writers. |

## What the draft already did well

The controller used the resource path /api/members and the appropriate HTTP
methods. DTOs kept JPA entities out of responses. Constructor injection,
201 creation, 204 deletion and 404 for missing IDs were already present.
The review added a Location header for newly created resources as a usability
improvement. It is not counted as a violation.

## Review feedback

The first corrected build returned 400 without field errors in four tests.
Spring's generic ProblemDetail handler took precedence. The member advice
now has explicit priority so clients can identify the invalid fields.
See [the test class](src/test/java/com/hcltraining/member/MemberApiTest.java)
and [HTTP checks](test-api.cjs) for the executable review.
