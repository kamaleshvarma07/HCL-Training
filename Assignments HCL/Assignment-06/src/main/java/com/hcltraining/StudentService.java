package com.hcltraining;

import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class StudentService {
    private final StudentRepository repository;

    public StudentService(StudentRepository repository) {
        this.repository = repository;
    }

    static class StudentNotFound extends RuntimeException {}

    private Student find(long id) {
        return repository.find(id).orElseThrow(StudentNotFound::new);
    }

    public synchronized List<StudentResponse> list() {
        return repository.findAll().stream().map(StudentResponse::from).toList();
    }

    public synchronized StudentResponse get(long id) {
        return StudentResponse.from(find(id));
    }

    public synchronized StudentResponse create(StudentRequest request) {
        return StudentResponse.from(repository.insert(request.name(), request.email()));
    }

    public synchronized StudentResponse replace(long id, StudentRequest request) {
        find(id);
        return StudentResponse.from(repository.save(new Student(id, request.name(), request.email())));
    }

    public synchronized StudentResponse patch(long id, StudentPatch changes) {
        Student old = find(id);
        String name = changes.name() == null ? old.name() : changes.name();
        String email = changes.email() == null ? old.email() : changes.email();
        return StudentResponse.from(repository.save(new Student(id, name, email)));
    }

    public synchronized void delete(long id) {
        find(id);
        repository.delete(id);
    }
}
