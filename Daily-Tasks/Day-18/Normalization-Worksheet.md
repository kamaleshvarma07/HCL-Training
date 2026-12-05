# College registrations normalization worksheet

The plan supplies the fields to model. The sample spreadsheet and these business rules are workshop assumptions. A section code identifies one offering of a course in one term, with one assigned faculty member and one fee due. A student can register once per section. The amount paid is the cumulative amount for that registration, so zero is valid. A faculty member can teach multiple sections. A course can have several sections, including in the same term.

## Flat spreadsheet

| Student ID | Student name | Section IDs | Terms | Course IDs | Course titles | Faculty IDs | Faculty names | Fees due | Fees paid |
|---|---|---|---|---|---|---|---|---|---|
| S01 | Asha | X01, X02 | 2026-Fall, 2026-Fall | C01, C02 | Databases, Java | F01, F02 | Roy, Devi | 100.00, 120.00 | 100.00, 0.00 |
| S02 | Ravi | X01 | 2026-Fall | C01 | Databases | F01 | Roy | 100.00 | 50.00 |

The first row uses parallel lists. Reordering one list can associate the wrong instructor, course, or fee with a section.

## First normal form

Split each repeated group into one row per student and section. Each cell is atomic. The composite candidate and primary key is **(student_id, section_id)**. Asha has two sections and X01 has two students, so neither column alone identifies a row.

| student_id | student_name | section_id | term | course_id | course_title | faculty_id | faculty_name | fee_due | fee_paid |
|---|---|---|---|---|---|---|---|---|---|
| S01 | Asha | X01 | 2026-Fall | C01 | Databases | F01 | Roy | 100.00 | 100.00 |
| S01 | Asha | X02 | 2026-Fall | C02 | Java | F02 | Devi | 120.00 | 0.00 |
| S02 | Ravi | X01 | 2026-Fall | C01 | Databases | F01 | Roy | 100.00 | 50.00 |

## Second normal form

Move fields that depend on only part of the key. The student's name depends on student ID. The section's term, course, instructor and fee due depend on section ID. Only the amount paid depends on the full registration key under these rules.

| Relation | Key | Other attributes |
|---|---|---|
| student | student_id | student_name |
| section | section_id | term, course_id, course_title, faculty_id, faculty_name, fee_due |
| registration | (student_id, section_id) | fee_paid |

This lets the college insert a student or a section before enrollment and change a student's name in one place. Course titles and faculty names still repeat across sections.

## Third normal form

Remove the transitive dependencies in section. `section_id → course_id → course_title` and `section_id → faculty_id → faculty_name` become separate relations. Term remains a scalar label because the worksheet supplies no separate attributes for it.

| Relation | Primary key | Foreign keys | Other attributes |
|---|---|---|---|
| student | student_id | — | student_name |
| course | course_id | — | course_title |
| faculty | faculty_id | — | faculty_name |
| section | section_id | course_id → course, faculty_id → faculty | term, fee_due |
| registration | (student_id, section_id) | student_id → student, section_id → section | fee_paid |

IDs are stable and unique by assumption. Names and titles may repeat, and a course, term and instructor combination may have multiple sections. Each final non-key field depends on its relation's key. Keep fees as exact decimals. In this exercise fees are nonnegative and the amount paid cannot exceed the section fee.

```mermaid
erDiagram
    STUDENT ||--o{ REGISTRATION : makes
    SECTION ||--o{ REGISTRATION : receives
    COURSE ||--o{ SECTION : offers
    FACULTY ||--o{ SECTION : teaches
```

Each registration has exactly one student and one section. Each section has exactly one course and one faculty member. A parent may exist before it has any children. Students and sections are many-to-many through registrations.

Joining registrations to sections and students, then sections to courses and faculty, reconstructs all three 1NF rows. Each join follows an ID to one parent, so it cannot multiply registrations. Updating a faculty name changes one row. Deleting the last registration in a section leaves the section, course, and instructor available.
