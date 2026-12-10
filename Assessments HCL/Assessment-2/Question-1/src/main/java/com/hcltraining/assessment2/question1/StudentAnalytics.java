package com.hcltraining.assessment2.question1;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.TreeMap;
import java.util.concurrent.CompletableFuture;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public final class StudentAnalytics {
    private static final double HIGH_SCORE_CUTOFF = 75.0;
    private static final Predicate<Student> SCORES_ABOVE_CUTOFF =
            student -> student.percentage() > HIGH_SCORE_CUTOFF;

    private final List<Student> students;

    public StudentAnalytics(List<Student> students) {
        this.students = List.copyOf(students);
    }

    public List<Student> above75Percent() {
        return students.stream().filter(SCORES_ABOVE_CUTOFF).toList();
    }

    public OptionalDouble averageMarks() {
        return averageMarks(students);
    }

    public List<Student> toppers() {
        var highestTotal = students.stream().mapToInt(Student::totalMarks).max();
        if (highestTotal.isEmpty()) {
            return List.of();
        }
        int highest = highestTotal.getAsInt();
        return sortedByTotal().stream().filter(student -> student.totalMarks() == highest).toList();
    }

    public List<Student> sortedByTotal() {
        return students.stream()
                .sorted(Comparator.comparingInt(Student::totalMarks).reversed()
                        .thenComparingInt(Student::id))
                .toList();
    }

    public Optional<Student> findStudent(int id) {
        return students.stream().filter(student -> student.id() == id).findFirst();
    }

    public Map<String, List<Student>> byDepartment() {
        var groups = students.stream().collect(Collectors.groupingBy(
                Student::department, TreeMap::new, Collectors.toUnmodifiableList()));
        return Collections.unmodifiableMap(groups);
    }

    public CompletableFuture<List<DepartmentReport>> departmentReportAsync() {
        return CompletableFuture.supplyAsync(() -> byDepartment().entrySet().stream()
                .map(entry -> {
                    var group = entry.getValue();
                    return new DepartmentReport(entry.getKey(), group.size(),
                            averageMarks(group).orElseThrow(),
                            group.stream().filter(SCORES_ABOVE_CUTOFF).count(),
                            group.stream().mapToInt(Student::totalMarks).max().orElseThrow());
                })
                .toList());
    }

    private static OptionalDouble averageMarks(List<Student> records) {
        return records.stream().mapToDouble(Student::percentage).average();
    }

    public record DepartmentReport(String department, int studentCount, double average,
                                   long above75Count, int highestTotal) { }
}
