package com.hcltraining.assignment2;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.stream.Collectors;

public final class Assignment02 {
    record Statistics(long passed, OptionalInt highest, OptionalDouble average) { }

    public static void main(String[] args) {
        List<Student> students = Student.sampleStudents();
        System.out.print(report(students));
        System.out.println(searchResult(students, 5));
        System.out.println(searchResult(students, 99));
    }

    static Statistics statistics(List<Student> students) {
        long passed = students.stream().filter(student -> student.marks() >= 50).count();
        OptionalInt highest = students.stream().mapToInt(Student::marks).max();
        OptionalDouble average = students.stream().mapToInt(Student::marks).average();
        return new Statistics(passed, highest, average);
    }

    static Optional<Student> findById(List<Student> students, int id) {
        return students.stream().filter(student -> student.studentId() == id).findFirst();
    }

    static String searchResult(List<Student> students, int id) {
        return findById(students, id)
                .map(student -> "Search ID " + id + ": " + row(student))
                .orElse("Search ID " + id + ": No student found");
    }

    static String grade(int marks) {
        if (marks < 0 || marks > 100) {
            throw new IllegalArgumentException("Marks must be between 0 and 100.");
        }
        return switch (marks / 10) {
            case 9, 10 -> "A+";
            case 8 -> "A";
            case 7 -> "B";
            case 6 -> "C";
            case 5 -> "D";
            default -> "F";
        };
    }

    static String report(List<Student> students) {
        Statistics stats = statistics(students);
        String highest = stats.highest().isPresent() ? Integer.toString(stats.highest().orElseThrow()) : "N/A";
        String average = stats.average().isPresent()
                ? String.format(Locale.ROOT, "%.2f", stats.average().orElseThrow()) : "N/A";
        String rows = students.isEmpty() ? "No students"
                : students.stream().map(Assignment02::row).collect(Collectors.joining("\n"));
        return """
                Student performance report
                ID | Name | Marks | Grade
                %s

                Total students: %d
                Passed students: %d
                Failed students: %d
                Highest mark: %s
                Average mark: %s
                """.formatted(rows, students.size(), stats.passed(), students.size() - stats.passed(),
                highest, average);
    }

    private static String row(Student student) {
        return student.studentId() + " | " + student.name() + " | "
                + student.marks() + " | " + grade(student.marks());
    }
}
