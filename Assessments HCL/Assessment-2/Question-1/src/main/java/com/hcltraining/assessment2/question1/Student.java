package com.hcltraining.assessment2.question1;

/** One immutable academic record, with each subject marked out of 100. */
public record Student(int id, String name, String department, int semester,
                      int subjectOne, int subjectTwo, int subjectThree) {
    private static final int MAX_MARK = 100;
    private static final int SUBJECT_COUNT = 3;

    public Student {
        if (id <= 0 || semester <= 0) {
            throw new IllegalArgumentException("Student ID and semester must be positive.");
        }
        if (name == null || name.isBlank() || department == null || department.isBlank()) {
            throw new IllegalArgumentException("Name and department are required.");
        }
        validateMark(subjectOne);
        validateMark(subjectTwo);
        validateMark(subjectThree);
        name = name.strip();
        department = department.strip();
    }

    public int totalMarks() {
        return subjectOne + subjectTwo + subjectThree;
    }

    public double percentage() {
        return (double) totalMarks() / SUBJECT_COUNT;
    }

    private static void validateMark(int mark) {
        if (mark < 0 || mark > MAX_MARK) {
            throw new IllegalArgumentException("Subject marks must be between 0 and 100.");
        }
    }
}
