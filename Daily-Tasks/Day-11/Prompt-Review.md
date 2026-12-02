# Prompt and review drill

Codex generated the three first-pass drafts in this session and then reviewed them. A Copilot Chat tool was unavailable. The comparison records design shortcomings under the corrected exercise requirements.

| Actual prompt given to Codex for the draft | Draft evidence | Issue and consequence | Correction | Verification |
|---|---|---|---|---|
| Generate a Java Student POJO. | [Vague draft](generated/VagueStudent.java.txt) uses a no-arg constructor and `setId`. | Default zero ID and mutable identity can break indexing. | Positive immutable ID. | Invalid ID rejected. |
| Generate a Java Student POJO. | Vague draft stores any name. | Null and blank names are accepted. | Validate and trim name at construction. | Blank rejected and trimmed name recovered. |
| Generate a Java Student POJO. | Vague draft inherits object equality and hashing. | Two instances for the same ID compare unequal. | Define equality and hash code from ID. | Same-ID equality and hash match. |
| Generate an immutable Java Student with a positive int ID, nonblank trimmed name, and ID-based equals and hashCode. | [Specific draft](generated/SpecificStudent.java.txt) has final fields and validation. | Use of `Objects.hash(id)` adds general-purpose varargs work for one primitive. | Use `Integer.hashCode(id)`. | Same-ID hash test. |
| Generate a Java StudentService to add students, find them by ID, and list them. | [Service draft](generated/StudentService.java.txt) returns the internal list. | External callers can bypass add validation or clear the roster. | Return `List.copyOf` snapshot. | Immutable and detached snapshot checks. |
| Generate a Java StudentService to add students, find them by ID, and list them. | Service draft adds null or duplicate entries. | Null breaks lookup and a duplicate ID makes lookup ambiguous. | Reject both and use an ID-indexed map. | Null and duplicate checks. |
| Generate a Java StudentService to add students, find them by ID, and list them. | Service draft returns null after a linear search. | Callers can dereference a missing result and the lookup scans the roster. | Use direct indexed lookup and an explicit required lookup failure. | Present and missing ID checks. |
