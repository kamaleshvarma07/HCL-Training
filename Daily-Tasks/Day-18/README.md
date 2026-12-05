# Day 18 — Relational Database Concepts

The **Daily Plan**, worksheet row **19**, identifies Day 18 by the entry `day-18: relational-database-concepts`. The hands-on task is to normalize a flat college registrations spreadsheet to third normal form and draw its ER diagram. The PEBT task is to draw an ER diagram for the project's catalog entities, including relationships and cardinalities. The completion criterion is a final design in **3NF with justified keys**. [Training workbook](<../../Project-Docs/PROJECT LIST & RUBRICS (2).xlsx>)

Module 5, section 24, pages 18–19, covers tables, candidate and primary keys, foreign keys, composite keys, cardinalities, normalization anomalies, and when a relational database fits. It uses MySQL 8 for SQL examples. The Day 18 deliverables are logical designs. Daily Plan row 20 assigns executable schema and seed scripts to Day 19. [Lecture materials](../../Project-Docs/Java_Full_Stack_Modules_2-5_Lecture_Materials.pdf#page=18)

## Hands-on workshop

The sample spreadsheet combines students, courses, faculty, and fees. The worksheet identifies what each row means, splits repeating groups into atomic rows, moves fields that depend on part of the composite key, and then separates course and faculty details. Its ER diagram shows how the final tables link. The sample rows and fee rules are workshop assumptions. [Normalization worksheet](Normalization-Worksheet.md)

## PEBT project design

The logical ER diagram uses all ten Core DB Entities from Project Catalog row 23. A household membership junction represents the catalog's shared-budget feature. The design documents key scope, recurring occurrence uniqueness, historical alerts, and how balances are derived. Mandatory NFR row 9 and catalog NFR-P4 guide the money and date types. RUBRICS row 21 provides the schema design and normalization criteria for Assessment 2. This deliverable covers the Day 18 design portion. [PEBT ER diagram](PEBT-ER-Diagram.md)

## Verification

The design checker uses only Python's standard library. Python 3.13.1 was used for the recorded run. From the repository root, run:

```powershell
python Daily-Tasks/Day-18/verify_design.py
```

The checker reads the documented sample, reconstructs all three atomic rows from the normalized relations, and checks empty data, zero, partial, and full payments, duplicate keys, conflicting data, out-of-range fees, and orphan references. It compares the PEBT diagram's 14 relationships with its foreign-key table and checks the catalog entity list and selected composite keys. Use a Mermaid-capable Markdown renderer to view both diagrams. [Design verification output](Run-Output.txt)

The existing Day 16 and Day 17 labs and PEBT sources compiled with JDK 21.0.12.1 using `javac --release 21`. Both labs and all seven PEBT regression harnesses ran successfully. [Java regression output](PEBT-Regression-Output.txt)

## Learning reflection

Start by defining what one row represents. In the workshop, a student's name belongs to the student, the fee due belongs to the section, and the amount paid belongs to the registration. This explains both the composite registration key and why moving the fee due to its own relation avoids repeated updates. The PEBT junction tables use the same reasoning to keep membership and tag assignments unique. An RDBMS fits both examples because users need consistent relationships and reports that join several kinds of records.
