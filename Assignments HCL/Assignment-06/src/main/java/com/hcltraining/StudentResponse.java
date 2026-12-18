package com.hcltraining;

public record StudentResponse(long id, String name, String email) {
    static StudentResponse from(Student student) {
        return new StudentResponse(student.id(), student.name(), student.email());
    }
}
