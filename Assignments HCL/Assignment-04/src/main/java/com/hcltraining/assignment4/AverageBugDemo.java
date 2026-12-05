package com.hcltraining.assignment4;

import java.util.List;
import java.util.Locale;

public class AverageBugDemo {
    public static void main(String[] args) {
        List<Student> students = List.of(
                new Student("S01", "Asha", 80),
                new Student("S02", "Ravi", 60),
                new Student("S03", "Meera", 40)
        );
        MarksAnalyzer analyzer = new MarksAnalyzer();
        long totalMarks = analyzer.totalMarks(students);
        int studentCount = students.size();
        int passingCount = 0;
        for (Student student : students) {
            if (student.isPassing()) {
                passingCount++;
            }
        }

        double incorrectAverage = (double) totalMarks / passingCount;
        double correctedAverage = analyzer.averageMarks(students).orElseThrow();
        System.out.printf(Locale.ROOT, "Expected average (%d / %d): 60.00%n",
                totalMarks, studentCount);
        System.out.printf(Locale.ROOT, "Observed faulty average (%d / %d): %.2f%n",
                totalMarks, passingCount, incorrectAverage);
        System.out.printf(Locale.ROOT, "Observed corrected average: %.2f%n", correctedAverage);
    }
}
