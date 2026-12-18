package com.hcltraining;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/students")
public class StudentController {
    private final StudentService service;

    public StudentController(StudentService service) {
        this.service = service;
    }

    @GetMapping
    public List<StudentResponse> list() {
        return service.list();
    }

    @GetMapping("/{id}")
    public StudentResponse get(@PathVariable long id) {
        return service.get(id);
    }

    @PostMapping
    public ResponseEntity<StudentResponse> create(@Valid @RequestBody StudentRequest request) {
        StudentResponse student = service.create(request);
        return ResponseEntity.created(URI.create("/students/" + student.id())).body(student);
    }

    @PutMapping("/{id}")
    public StudentResponse replace(@PathVariable long id, @Valid @RequestBody StudentRequest request) {
        return service.replace(id, request);
    }

    @PatchMapping("/{id}")
    public StudentResponse patch(@PathVariable long id, @Valid @RequestBody StudentPatch changes) {
        return service.patch(id, changes);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        service.delete(id);
    }
}
