package com.hcltraining.assignment1;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class Assignment01Test {
    @Test
    void fixtureContainsTenStudentsWithSevenPassing() {
        List<Student> students = Student.sampleStudents();
        assertEquals(10, students.size());
        assertEquals(7, students.stream().filter(Assignment01.passed).count());
    }

    @Test
    void predicateIncludesFiftyAndExcludesFortyNine() {
        assertFalse(Assignment01.passed.test(new Student(6, "Finley", 49)));
        assertTrue(Assignment01.passed.test(new Student(5, "Ellis", 50)));
    }

    @Test
    void recordAcceptsMinimumAndMaximumMarks() {
        assertEquals(0, new Student(1, "Example", 0).marks());
        assertEquals(100, new Student(1, "Example", 100).marks());
    }

    @Test
    void functionFormatsStudent() {
        assertEquals("1 | Avery | 95", Assignment01.display.apply(Student.sampleStudents().getFirst()));
    }

    @Test
    void consumerReceivesOnlyPassingStudentsInOrder() {
        List<String> printed = new ArrayList<>();
        Assignment01.printPassed(Student.sampleStudents(), printed::add);

        assertEquals(List.of("1 | Avery | 95", "2 | Blake | 82", "3 | Casey | 75",
                "4 | Devon | 68", "5 | Ellis | 50", "8 | Harper | 100", "10 | Jules | 74"), printed);
    }

    @Test
    void emptyCollectionProducesNoRows() {
        List<String> printed = new ArrayList<>();
        Assignment01.printPassed(List.of(), printed::add);

        assertTrue(printed.isEmpty());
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
