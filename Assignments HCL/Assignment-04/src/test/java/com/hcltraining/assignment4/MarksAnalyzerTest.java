package com.hcltraining.assignment4;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MarksAnalyzerTest {
    private final MarksAnalyzer analyzer = new MarksAnalyzer();

    @Test
    void calculatesTotalAndFractionalAverage() {
        List<Student> students = List.of(student(80), student(65));
        assertEquals(145, analyzer.totalMarks(students));
        assertEquals(72.5, analyzer.averageMarks(students).orElseThrow());
    }

    @Test
    void emptyCollectionHasZeroTotalAndNoAverage() {
        assertEquals(0, analyzer.totalMarks(List.of()));
        assertTrue(analyzer.averageMarks(List.of()).isEmpty());
    }

    @Test
    void singleStudentAverageIsThatStudentsMark() {
        assertEquals(42.0, analyzer.averageMarks(List.of(student(42))).orElseThrow());
    }

    @Test
    void includesFailingStudentsInAverageDenominator() {
        List<Student> students = List.of(student(80), student(60), student(40));
        assertEquals(60.0, analyzer.averageMarks(students).orElseThrow());
    }

    @Test
    void computesAverageEvenWhenNobodyPasses() {
        assertEquals(20.0, analyzer.averageMarks(List.of(student(0), student(40))).orElseThrow());
    }

    @Test
    void classifiesPassingAndFailingMarksAtThreshold() {
        assertFalse(student(49).isPassing());
        assertTrue(student(50).isPassing());
    }

    @Test
    void acceptsBoundaryMarks() {
        assertEquals(0, student(0).marks());
        assertEquals(100, student(100).marks());
    }

    @Test
    void rejectsMarksOutsideRange() {
        assertThrows(IllegalArgumentException.class, () -> student(-1));
        assertThrows(IllegalArgumentException.class, () -> student(101));
    }

    @Test
    void rejectsMissingStudentDetails() {
        assertThrows(IllegalArgumentException.class, () -> new Student(null, "Asha", 80));
        assertThrows(IllegalArgumentException.class, () -> new Student(" ", "Asha", 80));
        assertThrows(IllegalArgumentException.class, () -> new Student("S01", null, 80));
        assertThrows(IllegalArgumentException.class, () -> new Student("S01", " ", 80));
    }

    @Test
    void rejectsNullCollection() {
        assertThrows(NullPointerException.class, () -> analyzer.averageMarks(null));
    }

    private Student student(int marks) {
        return new Student("S01", "Asha", marks);
    }
}
