package com.hcltraining.member;

import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

// Handle field validation before the generic Spring ProblemDetail handler.
@org.springframework.core.annotation.Order(0)
@RestControllerAdvice
public class MemberAdvice {
    record FieldError(String field, String message) {}

    @ExceptionHandler
    ProblemDetail invalid(MethodArgumentNotValidException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST, "Correct the listed fields.");
        List<FieldError> errors = exception.getFieldErrors().stream()
                .map(error -> new FieldError(error.getField(), error.getDefaultMessage()))
                .toList();
        problem.setProperty("errors", errors);
        return problem;
    }

    // Let the database enforce uniqueness even when two requests arrive together.
    @ExceptionHandler
    ProblemDetail conflict(DataIntegrityViolationException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
                "Member data conflicts with a database constraint. Check email uniqueness.");
    }
}
