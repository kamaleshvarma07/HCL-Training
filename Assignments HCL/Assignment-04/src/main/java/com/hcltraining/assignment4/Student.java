package com.hcltraining.assignment4;

public record Student(String id, String name, int marks) {
    public Student {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Student ID is required.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Student name is required.");
        }
        if (marks < 0 || marks > 100) {
            throw new IllegalArgumentException("Marks must be between 0 and 100.");
        }
    }

    public boolean isPassing() {
        return marks >= 50;
    }
}
