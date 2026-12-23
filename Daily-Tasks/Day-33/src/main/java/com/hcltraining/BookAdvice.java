package com.hcltraining;

import jakarta.validation.ConstraintViolationException;
import java.util.List;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

// Keep rejected values and internal exception details out of the response.
@RestControllerAdvice
public class BookAdvice {
    record FieldError(String field, String message) {}

    private ProblemDetail invalid(List<FieldError> errors) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST, "Check the fields listed in errors.");
        problem.setProperty("errors", errors);
        return problem;
    }

    // Spring validates POST and PUT before invoking the controller.
    @ExceptionHandler
    ProblemDetail invalidDto(MethodArgumentNotValidException exception) {
        return invalid(exception.getFieldErrors().stream()
                .map(error -> new FieldError(error.getField(), error.getDefaultMessage()))
                .toList());
    }

    // PATCH validates the complete record after combining old and new fields.
    @ExceptionHandler
    ProblemDetail invalidPatch(ConstraintViolationException exception) {
        return invalid(exception.getConstraintViolations().stream()
                .map(error -> new FieldError(error.getPropertyPath().toString(), error.getMessage()))
                .toList());
    }

    @ExceptionHandler
    ProblemDetail invalidField(InvalidField exception) {
        return invalid(List.of(new FieldError(exception.field, exception.getMessage())));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    ProblemDetail unreadable() {
        return invalid(List.of(new FieldError("body", "provide a valid JSON object with text fields")));
    }

    @ExceptionHandler
    ProblemDetail invalidId(MethodArgumentTypeMismatchException exception) {
        return invalid(List.of(new FieldError(exception.getName(), "must be a whole number")));
    }

    @ExceptionHandler
    ProblemDetail conflict(org.springframework.dao.OptimisticLockingFailureException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "Book changed. Read it again.");
    }

    @ExceptionHandler
    ProblemDetail missing(ResponseStatusException exception) {
        if (exception.getStatusCode().value() == 409) {
            return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, exception.getReason());
        }
        return ProblemDetail.forStatusAndDetail(exception.getStatusCode(), "Resource not found.");
    }
}

// A PATCH key or value may be invalid before we can construct a DTO.
class InvalidField extends RuntimeException {
    final String field;

    InvalidField(String field, String message) {
        super(message);
        this.field = field;
    }
}
