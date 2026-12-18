package com.hcltraining;

import java.util.*;
import org.springframework.stereotype.Repository;

@Repository
public class StudentRepository {
    private final Map<Long, Student> records = new LinkedHashMap<>();
    private long nextId = 1;

    List<Student> findAll() {
        return List.copyOf(records.values());
    }

    Optional<Student> find(long id) {
        return Optional.ofNullable(records.get(id));
    }

    Student insert(String name, String email) {
        return save(new Student(nextId++, name, email));
    }

    Student save(Student student) {
        records.put(student.id(), student);
        return student;
    }

    void delete(long id) {
        records.remove(id);
    }
}
