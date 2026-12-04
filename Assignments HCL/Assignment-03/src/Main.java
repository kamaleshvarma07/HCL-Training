import java.util.List;
import java.util.Optional;

public class Main {
    private static final String TITLE = "Student Roster and Marks";

    public static void main(String[] args) {
        List<Student> students = List.of(
                new Student(101, "Avery", 86),
                new Student(102, "Blake", 72),
                new Student(103, "Casey", 49));

        System.out.println(TITLE);
        for (Student student : students) {
            System.out.println(formatStudent(student));
        }
        printSearch(students, 102);
        printSearch(students, 999);
    }

    private static void printSearch(List<Student> students, int id) {
        String result = findById(students, id).map(Main::formatStudent).orElse("No student found");
        System.out.println("Search " + id + ": " + result);
    }

    private static Optional<Student> findById(List<Student> students, int id) {
        for (Student student : students) {
            if (student.id() == id) {
                return Optional.of(student);
            }
        }
        return Optional.empty();
    }

    private static String formatStudent(Student student) {
        return student.id() + " | " + student.name() + " | " + student.marks();
    }
}
