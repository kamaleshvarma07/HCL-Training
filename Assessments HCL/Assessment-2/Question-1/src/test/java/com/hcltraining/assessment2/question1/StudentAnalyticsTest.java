package com.hcltraining.assessment2.question1;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class StudentAnalyticsTest {
    private static final Student BELOW = new Student(1, "Asha", "Computing", 3, 74, 75, 75);
    private static final Student EXACT = new Student(2, "Ben", "Computing", 3, 75, 75, 75);
    private static final Student ABOVE = new Student(3, "Charu", "Electronics", 2, 76, 75, 75);
    private static final Student TIED_FIRST = new Student(4, "Dev", "Electronics", 2, 90, 80, 100);
    private static final Student TIED_SECOND = new Student(5, "Esha", "Computing", 4, 91, 89, 90);

    private final StudentAnalytics analytics = new StudentAnalytics(
            List.of(BELOW, EXACT, ABOVE, TIED_SECOND, TIED_FIRST));

    @Test
    void filtersStrictlyAbove75Percent() {
        assertEquals(List.of(ABOVE, TIED_SECOND, TIED_FIRST), analytics.above75Percent());
        assertEquals(75.0, EXACT.percentage());
    }

    @Test
    void calculatesStudentAndCohortAverages() {
        assertEquals(226.0 / 3, ABOVE.percentage(), 0.000_001);
        assertEquals(81.0, analytics.averageMarks().orElseThrow(), 0.000_001);
    }

    @Test
    void sortsByDescendingTotalWithIdAsTieBreaker() {
        assertEquals(List.of(TIED_FIRST, TIED_SECOND, ABOVE, EXACT, BELOW), analytics.sortedByTotal());
    }

    @Test
    void returnsAllTiedToppers() {
        assertEquals(List.of(TIED_FIRST, TIED_SECOND), analytics.toppers());
    }

    @Test
    void returnsSingleTopperWhenTheHighestTotalIsUnique() {
        assertEquals(List.of(ABOVE), new StudentAnalytics(List.of(EXACT, ABOVE)).toppers());
    }

    @Test
    void groupsByDepartmentInAlphabeticalOrder() {
        var groups = analytics.byDepartment();
        assertEquals(List.of("Computing", "Electronics"), List.copyOf(groups.keySet()));
        assertEquals(List.of(BELOW, EXACT, TIED_SECOND), groups.get("Computing"));
        assertEquals(List.of(ABOVE, TIED_FIRST), groups.get("Electronics"));
    }

    @Test
    void canFindAnExistingStudent() {
        assertEquals(EXACT, analytics.findStudent(2).orElseThrow());
    }

    @Test
    void missingIdReturnsAnEmptyOptional() {
        assertTrue(analytics.findStudent(999).isEmpty());
    }

    @Test
    void asynchronousReportCompletesWithExpectedDepartmentStatistics() throws Exception {
        var report = analytics.departmentReportAsync().get(5, TimeUnit.SECONDS);
        assertEquals(List.of("Computing", "Electronics"),
                report.stream().map(StudentAnalytics.DepartmentReport::department).toList());

        var computing = report.getFirst();
        assertEquals(3, computing.studentCount());
        assertEquals(719.0 / 9, computing.average(), 0.000_001);
        assertEquals(1, computing.above75Count());
        assertEquals(270, computing.highestTotal());

        var electronics = report.getLast();
        assertEquals(2, electronics.studentCount());
        assertEquals(496.0 / 6, electronics.average(), 0.000_001);
        assertEquals(2, electronics.above75Count());
        assertEquals(270, electronics.highestTotal());
    }

    @Test
    void emptyDatasetHasNoAverageToppersOrDepartmentRows() throws Exception {
        var empty = new StudentAnalytics(List.of());
        assertTrue(empty.averageMarks().isEmpty());
        assertTrue(empty.toppers().isEmpty());
        assertTrue(empty.departmentReportAsync().get(5, TimeUnit.SECONDS).isEmpty());
    }

    @Test
    void analyticsKeepsAnImmutableCopyAndExposesReadOnlyGroups() {
        var source = new ArrayList<>(List.of(EXACT));
        var snapshot = new StudentAnalytics(source);
        source.clear();
        assertEquals(EXACT, snapshot.findStudent(EXACT.id()).orElseThrow());

        var groups = snapshot.byDepartment();
        assertThrows(UnsupportedOperationException.class, groups::clear);
        assertThrows(UnsupportedOperationException.class, groups.get("Computing")::clear);
    }

    @Test
    void acceptsZeroAndHundredAsSubjectMarks() {
        assertEquals(100, new Student(6, "Farah", "Computing", 3, 0, 100, 0).totalMarks());
    }

    @Test
    void rejectsMarksOutsideRange() {
        assertThrows(IllegalArgumentException.class,
                () -> new Student(6, "Farah", "Computing", 3, -1, 75, 75));
        assertThrows(IllegalArgumentException.class,
                () -> new Student(6, "Farah", "Computing", 3, 75, 75, 101));
    }
}
