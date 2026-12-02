import java.util.List;

public final class Assignment02Test {
    private static int checks;

    public static void main(String[] args) {
        List<Student> students = Student.sampleStudents();
        var stats = Assignment02.statistics(students);
        check(students.size() == 10, "ten students");
        check(stats.passed() == 7, "seven passed");
        check(students.size() - stats.passed() == 3, "three failed");
        check(stats.highest().orElseThrow() == 100, "highest is 100");
        check(Math.abs(stats.average().orElseThrow() - 62.8) < 1e-9, "average is 62.80");
        check(Assignment02.findById(students, 5).orElseThrow().name().equals("Ellis"), "existing ID");
        check(Assignment02.findById(students, 99).isEmpty(), "missing ID");
        check(Assignment02.searchResult(students, 99).equals("Search ID 99: No student found"),
                "safe missing display");
        var empty = Assignment02.statistics(List.of());
        check(empty.passed() == 0 && empty.highest().isEmpty() && empty.average().isEmpty(), "empty stats");
        check(Assignment02.findById(List.of(), 1).isEmpty(), "empty search");
        check(Assignment02.report(List.of()).contains("Highest mark: N/A\nAverage mark: N/A"), "empty report");
        int[] boundaries = {0, 49, 50, 59, 60, 69, 70, 79, 80, 89, 90, 100};
        String[] grades = {"F", "F", "D", "D", "C", "C", "B", "B", "A", "A", "A+", "A+"};
        for (int i = 0; i < boundaries.length; i++) {
            check(Assignment02.grade(boundaries[i]).equals(grades[i]), "grade at " + boundaries[i]);
        }
        rejects(() -> Assignment02.grade(-1), "grade rejects -1");
        rejects(() -> Assignment02.grade(101), "grade rejects 101");
        var original = java.util.Locale.getDefault();
        try {
            java.util.Locale.setDefault(java.util.Locale.GERMANY);
            String report = Assignment02.report(students);
            check(report.contains("Student performance report\nID | Name | Marks | Grade\n")
                    && report.contains("8 | Harper | 100 | A+")
                    && report.contains("Total students: 10\nPassed students: 7\nFailed students: 3\n"
                            + "Highest mark: 100\nAverage mark: 62.80"), "report and locale-stable average");
        } finally {
            java.util.Locale.setDefault(original);
        }
        rejects(() -> new Student(0, "Example", 50), "zero ID rejected");
        rejects(() -> new Student(-1, "Example", 50), "negative ID rejected");
        rejects(() -> new Student(1, null, 50), "null name rejected");
        rejects(() -> new Student(1, " \t", 50), "blank name rejected");
        rejects(() -> new Student(1, "Example", -1), "negative marks rejected");
        rejects(() -> new Student(1, "Example", 101), "marks above 100 rejected");
        System.out.println("PASS: " + checks + " checks");
    }

    private static void check(boolean passed, String label) {
        if (!passed) {
            throw new AssertionError(label);
        }
        checks++;
        System.out.println("PASS: " + label);
    }

    private static void rejects(Runnable operation, String label) {
        try {
            operation.run();
        } catch (IllegalArgumentException expected) {
            check(true, label);
            return;
        }
        throw new AssertionError(label);
    }
}
