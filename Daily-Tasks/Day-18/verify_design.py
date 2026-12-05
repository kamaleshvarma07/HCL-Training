"""Check the documented examples using only the Python standard library."""

from decimal import Decimal
from pathlib import Path
import re


HERE = Path(__file__).resolve().parent
ZERO = Decimal("0")


def read_table(document, header):
    lines = document.splitlines()
    start = next(i for i, line in enumerate(lines) if line.startswith(header))
    table_rows = []
    for line in lines[start + 2:]:
        if not line.startswith("|"):
            break
        table_rows.append(tuple(cell.strip() for cell in line.strip("|").split("|")))
    return table_rows


def require(condition, message):
    if not condition:
        raise ValueError(message)


def remember(rows, key, value):
    require(rows.setdefault(key, value) == value, f"Conflicting attributes for {key}")


def normalize(rows):
    students, courses, faculty, sections, registrations = {}, {}, {}, {}, {}
    for student, name, section, term, course, title, teacher, teacher_name, due, paid in rows:
        fee_due, fee_paid = Decimal(due), Decimal(paid)
        require(ZERO <= fee_paid <= fee_due, "Fee paid outside the allowed range")
        key = (student, section)
        require(key not in registrations, "Duplicate registration")
        remember(students, student, name)
        remember(courses, course, title)
        remember(faculty, teacher, teacher_name)
        remember(sections, section, (term, course, teacher, due))
        registrations[key] = paid
    return students, courses, faculty, sections, registrations


def reconstruct(students, courses, faculty, sections, registrations):
    rows = []
    for (student, section), paid in registrations.items():
        term, course, teacher, due = sections[section]
        rows.append((student, students[student], section, term, course,
                     courses[course], teacher, faculty[teacher], due, paid))
    return rows


def expect_error(error_type, message, operation):
    try:
        operation()
    except error_type as error:
        require(message in str(error), f"Unexpected error: {error}")
        return
    raise AssertionError(f"Expected {error_type.__name__}: {message}")


def verify_college():
    document = (HERE / "Normalization-Worksheet.md").read_text(encoding="utf-8")
    rows = read_table(document, "| student_id | student_name |")
    tables = normalize(rows)
    require(len(rows) == 3 and reconstruct(*tables) == rows, "1NF round trip changed the rows")
    require(tuple(map(len, tables)) == (2, 2, 2, 2, 3), "Unexpected table sizes")
    print("PASS: 3NF decomposition reconstructs all three 1NF rows with exact fees")

    require(reconstruct(*normalize([])) == [], "Empty worksheet changed")
    require({Decimal(row[-1]) for row in rows} == {ZERO, Decimal("50"), Decimal("100")},
            "Expected zero, partial and full payment examples")
    print("PASS: empty worksheet and zero, partial and full payments")

    expect_error(ValueError, "Duplicate registration", lambda: normalize(rows + [rows[0]]))
    conflict = rows[1][:1] + ("Different Name",) + rows[1][2:]
    expect_error(ValueError, "Conflicting attributes", lambda: normalize([rows[0], conflict]))
    for invalid_fee in ("-0.01", "100.01"):
        invalid = rows[0][:-1] + (invalid_fee,)
        expect_error(ValueError, "outside the allowed range", lambda: normalize([invalid]))
    students, courses, faculty, sections, registrations = tables
    sections_without_x01 = sections.copy()
    del sections_without_x01["X01"]
    expect_error(KeyError, "X01",
                 lambda: reconstruct(students, courses, faculty, sections_without_x01, registrations))
    print("PASS: duplicate keys, conflicting student data, invalid fees and orphan sections detected")


def verify_pebt():
    document = (HERE / "PEBT-ER-Diagram.md").read_text(encoding="utf-8")
    rows = read_table(document, "| Entity | Primary key |")
    catalog = set("account category txn tag txn_tag recurring_rule budget alert household app_user".split())
    entities = {row[0] for row in rows}
    require(len(rows) == 11 and entities == catalog | {"household_member"}, "Wrong entity coverage")

    expected = set()
    for child, _, foreign_keys, _ in rows:
        for parent, optional in re.findall(r"→ (\w+)( \(optional\))?", foreign_keys):
            expected.add((parent, "o|" if optional else "||", child))
    edges = re.findall(r"(?m)^    (\w+) (\|\||o\|)--o\{ (\w+) :", document)
    actual = {(parent.lower(), cardinality, child.lower()) for parent, cardinality, child in edges}
    require(len(edges) == len(actual) == len(expected) == 14 and actual == expected,
            "Diagram edges and foreign key table differ")
    require(("recurring_rule", "o|", "txn") in actual, "Recurring rule must be optional")
    for junction, key in (("household_member", "(household_id, user_id)"),
                          ("txn_tag", "(txn_id, tag_id)"),
                          ("alert", "(budget_id, threshold_percent)")):
        require(any(row[:2] == (junction, key) for row in rows), f"Missing composite key for {junction}")
    print("PASS: 10 catalog entities plus membership, all 14 edges, optional rule and composite keys")


if __name__ == "__main__":
    verify_college()
    verify_pebt()
