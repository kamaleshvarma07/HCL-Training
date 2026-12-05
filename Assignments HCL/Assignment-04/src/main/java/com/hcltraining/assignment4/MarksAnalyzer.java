package com.hcltraining.assignment4;

import java.util.List;
import java.util.Objects;
import java.util.OptionalDouble;

public class MarksAnalyzer {
    public long totalMarks(List<Student> students) {
        Objects.requireNonNull(students, "students");
        long total = 0;
        for (Student student : students) {
            total += student.marks();
        }
        return total;
    }

    public OptionalDouble averageMarks(List<Student> students) {
        long total = totalMarks(students);
        return students.isEmpty()
                ? OptionalDouble.empty()
                : OptionalDouble.of((double) total / students.size());
    }
}
