package com.hcltraining.assignment2;

import java.util.List;
import java.util.Locale;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class Assignment02Test {
    @Test
    void calculatesSampleStatistics() {
        List<Student> students = Student.sampleStudents();
        var stats = Assignment02.statistics(students);

        assertEquals(10, students.size());
        assertEquals(7, stats.passed());
        assertEquals(3, students.size() - stats.passed());
        assertEquals(100, stats.highest().orElseThrow());
        assertEquals(62.8, stats.average().orElseThrow(), 1e-9);
    }

    @Test
    void findsStudentById() {
        var result = Assignment02.findById(Student.sampleStudents(), 5);

        assertTrue(result.isPresent());
        assertEquals(new Student(5, "Ellis", 50), result.orElseThrow());
    }

    @Test
    void missingStudentHasEmptyOptionalAndReadableMessage() {
        List<Student> students = Student.sampleStudents();

        assertFalse(Assignment02.findById(students, 99).isPresent());
        assertEquals("Search ID 99: No student found", Assignment02.searchResult(students, 99));
    }

    @Test
    void handlesEmptyCollections() {
        List<Student> students = List.of();
        var stats = Assignment02.statistics(students);

        assertEquals(0, stats.passed());
        assertTrue(stats.highest().isEmpty());
        assertTrue(stats.average().isEmpty());
        assertTrue(Assignment02.findById(students, 1).isEmpty());
        assertTrue(Assignment02.report(students).contains("Highest mark: N/A\nAverage mark: N/A"));
    }

    @ParameterizedTest
    @CsvSource({
        "0, F", "49, F", "50, D", "59, D", "60, C", "69, C",
        "70, B", "79, B", "80, A", "89, A", "90, A+", "100, A+"
    })
    void gradesBothEndsOfEveryRange(int marks, String grade) {
        assertEquals(grade, Assignment02.grade(marks));
    }

    @Test
    void rejectsOutOfRangeGrades() {
        assertThrows(IllegalArgumentException.class, () -> Assignment02.grade(-1));
        assertThrows(IllegalArgumentException.class, () -> Assignment02.grade(101));
    }

    @Test
    void reportKeepsDecimalPointUnderGermanLocale() {
        Locale original = Locale.getDefault();
        Locale format = Locale.getDefault(Locale.Category.FORMAT);
        Locale display = Locale.getDefault(Locale.Category.DISPLAY);
        try {
            Locale.setDefault(Locale.GERMANY);
            String report = Assignment02.report(Student.sampleStudents());

            assertTrue(report.startsWith("Student performance report\nID | Name | Marks | Grade\n"));
            assertTrue(report.contains("8 | Harper | 100 | A+"));
            assertTrue(report.contains("""
                    Total students: 10
                    Passed students: 7
                    Failed students: 3
                    Highest mark: 100
                    Average mark: 62.80
                    """));
        } finally {
            Locale.setDefault(original);
            Locale.setDefault(Locale.Category.FORMAT, format);
            Locale.setDefault(Locale.Category.DISPLAY, display);
        }
    }

    @Test
    void rejectsInvalidStudentIds() {
        assertThrows(IllegalArgumentException.class, () -> new Student(0, "Example", 50));
        assertThrows(IllegalArgumentException.class, () -> new Student(-1, "Example", 50));
    }

    @Test
    void rejectsInvalidStudentNames() {
        assertThrows(IllegalArgumentException.class, () -> new Student(1, null, 50));
        assertThrows(IllegalArgumentException.class, () -> new Student(1, " \t", 50));
    }

    @Test
    void rejectsInvalidStudentMarks() {
        assertThrows(IllegalArgumentException.class, () -> new Student(1, "Example", -1));
        assertThrows(IllegalArgumentException.class, () -> new Student(1, "Example", 101));
    }
}
