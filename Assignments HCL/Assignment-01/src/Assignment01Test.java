import java.util.List;

public final class Assignment01Test {
    private static int checks;

    public static void main(String[] args) {
        List<Student> students = Student.sampleStudents();
        check(students.size() == 10, "ten students");
        check(students.stream().filter(Assignment01.passed).count() == 7, "seven passed");
        check(!Assignment01.passed.test(students.get(5)), "49 excluded");
        check(Assignment01.passed.test(students.get(4)), "50 included");
        check(new Student(1, "Example", 0).marks() == 0, "0 accepted");
        check(new Student(1, "Example", 100).marks() == 100, "100 accepted");
        check(Assignment01.display.apply(students.getFirst()).equals("1 | Avery | 95"), "display string");
        var printed = new java.util.ArrayList<String>();
        Assignment01.printPassed(students, printed::add);
        check(printed.equals(List.of("1 | Avery | 95", "2 | Blake | 82", "3 | Casey | 75",
                "4 | Devon | 68", "5 | Ellis | 50", "8 | Harper | 100", "10 | Jules | 74")),
                "consumer gets only passed rows in order");
        printed.clear();
        Assignment01.printPassed(List.of(), printed::add);
        check(printed.isEmpty(), "empty collection prints no passed rows");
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
