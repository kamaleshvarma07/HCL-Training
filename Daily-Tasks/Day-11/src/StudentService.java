import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class StudentService {
    private final Map<Integer, Student> students = new LinkedHashMap<>();

    public void add(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("Student is required");
        }
        if (students.putIfAbsent(student.getId(), student) != null) {
            throw new IllegalArgumentException("Duplicate student ID " + student.getId());
        }
    }

    public Student requireById(int id) {
        Student student = students.get(id);
        if (student == null) {
            throw new IllegalArgumentException("Student ID " + id + " was not found");
        }
        return student;
    }

    public List<Student> getStudents() {
        return List.copyOf(students.values());
    }
}
