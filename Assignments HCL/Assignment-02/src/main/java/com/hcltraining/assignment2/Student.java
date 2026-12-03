package com.hcltraining.assignment2;

public record Student(int studentId, String name, int marks) {
    public Student {
        if (studentId <= 0) {
            throw new IllegalArgumentException("Student ID must be positive.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Student name is required.");
        }
        if (marks < 0 || marks > 100) {
            throw new IllegalArgumentException("Marks must be between 0 and 100.");
        }
    }

    public static java.util.List<Student> sampleStudents() {
        return java.util.List.of(
                new Student(1, "Avery", 95),
                new Student(2, "Blake", 82),
                new Student(3, "Casey", 75),
                new Student(4, "Devon", 68),
                new Student(5, "Ellis", 50),
                new Student(6, "Finley", 49),
                new Student(7, "Gray", 35),
                new Student(8, "Harper", 100),
                new Student(9, "Indigo", 0),
                new Student(10, "Jules", 74));
    }
}
