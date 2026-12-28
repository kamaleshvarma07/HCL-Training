package com.hcltraining.assignment8;

import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.OptionalInt;

public final class StudentService {
    public interface MarksRepository {
        OptionalInt findMarks(long studentId);
    }

    public enum Grade { FAIL, PASS, DISTINCTION }

    private final MarksRepository repository;

    public StudentService(MarksRepository repository) {
        this.repository = Objects.requireNonNull(repository);
    }

    public Grade gradeFor(long studentId) {
        if (studentId <= 0) {
            throw new IllegalArgumentException("Student ID must be positive");
        }
        int marks = repository.findMarks(studentId)
                .orElseThrow(() -> new NoSuchElementException("Marks unavailable"));
        return grade(marks);
    }

    public static Grade grade(int marks) {
        if (marks < 0 || marks > 100) {
            throw new IllegalArgumentException("Marks must be between 0 and 100");
        }
        if (marks < 50) {
            return Grade.FAIL;
        }
        return marks < 75 ? Grade.PASS : Grade.DISTINCTION;
    }
}
