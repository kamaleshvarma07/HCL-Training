package com.hcltraining.assignment1;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

public final class Assignment01 {
    static final Predicate<Student> passed = student -> student.marks() >= 50;
    static final Function<Student, String> display = student ->
            student.studentId() + " | " + student.name() + " | " + student.marks();

    public static void main(String[] args) {
        List<Student> students = Student.sampleStudents();
        Consumer<String> printer = System.out::println;
        printer.accept("All students");
        for (Student student : students) {
            printer.accept(display.apply(student));
        }
        printer.accept("\nPassed students");
        printPassed(students, printer);
    }

    static void printPassed(List<Student> students, Consumer<String> printer) {
        for (Student student : students) {
            if (passed.test(student)) {
                printer.accept(display.apply(student));
            }
        }
    }
}
