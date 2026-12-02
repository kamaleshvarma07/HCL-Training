public final class StudentReview {
    public static void main(String[] args) {
        StudentService service = new StudentService();
        Student original = new Student(7, " Sample ");
        var snapshot = service.getStudents();
        service.add(original);
        check(snapshot.isEmpty() && service.getStudents().size() == 1, "detached roster snapshot");
        check(service.requireById(7).getName().equals("Sample"), "lookup and trimmed name");
        Student sameIdentity = new Student(7, "Other");
        check(original.equals(sameIdentity) && original.hashCode() == sameIdentity.hashCode(),
                "ID equality and consistent hash");
        rejects("invalid ID", () -> new Student(0, "Sample"));
        rejects("blank name", () -> new Student(1, " "));
        rejects("null student", () -> service.add(null));
        rejects("duplicate student", () -> service.add(sameIdentity));
        rejects("missing ID", () -> service.requireById(8));
        try {
            service.getStudents().clear();
            throw new AssertionError("Expected immutable roster");
        } catch (UnsupportedOperationException expected) {
            System.out.println("PASS: immutable roster");
        }
    }

    private static void check(boolean condition, String test) {
        if (!condition) throw new AssertionError(test);
        System.out.println("PASS: " + test);
    }

    private static void rejects(String test, Runnable action) {
        try {
            action.run();
            throw new AssertionError("Expected rejection: " + test);
        } catch (IllegalArgumentException expected) {
            System.out.println("PASS: " + test);
        }
    }
}
