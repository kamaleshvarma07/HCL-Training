package com.hcltraining.assignment8;

import com.hcltraining.assignment8.StudentService.Grade;
import java.util.NoSuchElementException;
import java.util.OptionalInt;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {
    @Mock
    private StudentService.MarksRepository repository;

    @ParameterizedTest(name = "{0} marks gives {1}")
    @CsvSource({"0, FAIL", "49, FAIL", "50, PASS", "74, PASS",
                "75, DISTINCTION", "100, DISTINCTION"})
    void checksGradeBoundaries(int marks, Grade expected) {
        assertEquals(expected, StudentService.grade(marks));
    }

    @Test
    void rejectsOutOfRangeMarks() {
        assertThrows(IllegalArgumentException.class, () -> StudentService.grade(-1));
        assertThrows(IllegalArgumentException.class, () -> StudentService.grade(101));
    }

    @Test
    void gradesTheRequestedStudent() {
        Mockito.when(repository.findMarks(7)).thenReturn(OptionalInt.of(65));
        assertEquals(Grade.PASS, new StudentService(repository).gradeFor(7));
        Mockito.verify(repository).findMarks(7);
    }

    @Test
    void distinguishesMissingMarksFromZero() {
        Mockito.when(repository.findMarks(8)).thenReturn(OptionalInt.empty());
        var service = new StudentService(repository);
        assertThrows(NoSuchElementException.class, () -> service.gradeFor(8));
        Mockito.verify(repository).findMarks(8);
    }

    @Test
    void rejectsInvalidIdBeforeLookup() {
        var service = new StudentService(repository);
        assertThrows(IllegalArgumentException.class, () -> service.gradeFor(0));
        Mockito.verifyNoInteractions(repository);
    }
}
