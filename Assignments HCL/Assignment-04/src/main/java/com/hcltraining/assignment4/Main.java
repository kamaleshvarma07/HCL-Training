package com.hcltraining.assignment4;

import java.util.List;
import java.util.Locale;

public class Main {
    public static void main(String[] args) {
        List<Student> students = List.of(
                new Student("S01", "Asha", 80),
                new Student("S02", "Ravi", 60),
                new Student("S03", "Meera", 40)
        );
        MarksAnalyzer analyzer = new MarksAnalyzer();

        System.out.println("Student Marks Analyzer");
        for (Student student : students) {
            System.out.printf("%s | %s | %d | %s%n", student.id(), student.name(),
                    student.marks(), student.isPassing() ? "Pass" : "Fail");
        }
        System.out.println("Total marks: " + analyzer.totalMarks(students));
        analyzer.averageMarks(students).ifPresentOrElse(
                average -> System.out.printf(Locale.ROOT, "Average marks: %.2f%n", average),
                () -> System.out.println("Average marks: N/A"));
    }
}
