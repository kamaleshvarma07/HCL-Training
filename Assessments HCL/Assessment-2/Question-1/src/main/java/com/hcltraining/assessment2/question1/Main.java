package com.hcltraining.assessment2.question1;

import java.util.List;
import java.util.Locale;

public class Main {
    public static void main(String[] args) {
        var students = sampleStudents();
        var analytics = new StudentAnalytics(students);
        var departmentReport = analytics.departmentReportAsync();

        System.out.println("Student Performance Analytics and Management System");
        System.out.println("Student records (" + students.size() + ")");
        printStudents(students);

        System.out.println("\nStudents strictly above 75%");
        printStudents(analytics.above75Percent());
        analytics.averageMarks().ifPresent(
                average -> System.out.printf(Locale.ROOT, "\nCohort average: %.2f%%%n", average));

        System.out.println("\nToppers");
        printStudents(analytics.toppers());
        System.out.println("\nRanking by total marks");
        printStudents(analytics.sortedByTotal());

        System.out.println("\nDepartment groups");
        analytics.byDepartment().forEach((department, group) ->
                System.out.println(department + ": " + group.stream().map(Student::name).toList()));

        System.out.println("\nStudent lookups");
        printLookup(analytics, 101);
        printLookup(analytics, 999);

        System.out.println("\nDepartment performance report (generated asynchronously)");
        departmentReport.join().forEach(Main::printDepartment);
    }

    private static void printLookup(StudentAnalytics analytics, int id) {
        analytics.findStudent(id).ifPresentOrElse(
                student -> System.out.printf("%d -> %s%n", id, student.name()),
                () -> System.out.printf("%d -> Student record not found%n", id));
    }

    private static void printStudents(List<Student> students) {
        System.out.printf("%-4s %-10s %-12s %-8s %4s %4s %4s %5s %8s%n",
                "ID", "Name", "Department", "Semester", "S1", "S2", "S3", "Total", "Average");
        students.forEach(student -> System.out.printf(Locale.ROOT,
                "%-4d %-10s %-12s %-8d %4d %4d %4d %5d %7.2f%%%n",
                student.id(), student.name(), student.department(), student.semester(),
                student.subjectOne(), student.subjectTwo(), student.subjectThree(),
                student.totalMarks(), student.percentage()));
    }

    private static void printDepartment(StudentAnalytics.DepartmentReport report) {
        System.out.printf(Locale.ROOT, "%s | students %d | average %.2f%% | above 75%% %d | top total %d%n",
                report.department(), report.studentCount(), report.average(),
                report.above75Count(), report.highestTotal());
    }

    private static List<Student> sampleStudents() {
        return List.of(
                new Student(101, "Asha", "Computing", 3, 97, 94, 91),
                new Student(102, "Ben", "Computing", 3, 75, 75, 75),
                new Student(103, "Charu", "Electronics", 4, 90, 96, 96),
                new Student(104, "Dev", "Electronics", 4, 72, 76, 78),
                new Student(105, "Esha", "Mechanical", 3, 74, 75, 75),
                new Student(106, "Farah", "Computing", 2, 84, 88, 86),
                new Student(107, "Gita", "Mechanical", 2, 68, 70, 72),
                new Student(108, "Hari", "Electronics", 2, 60, 66, 72),
                new Student(109, "Isha", "Mechanical", 4, 80, 83, 88),
                new Student(110, "Jai", "Computing", 4, 52, 65, 69));
    }
}
