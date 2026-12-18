package com.hcltraining.api.exception;

import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.ConcurrencyFailureException;
import org.springframework.http.*;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

// One advice handles every controller. Never send a JDBC message or stack trace to the client.
@RestControllerAdvice
public class ApiAdvice {
    public static ProblemDetail problem(HttpStatusCode status, String message, List<String> errors) {
        var body = ProblemDetail.forStatusAndDetail(status, message);
        body.setProperty("errors", errors);
        return body;
    }

    @ExceptionHandler(ApiFailure.class)
    ProblemDetail business(ApiFailure failure) {
        return problem(failure.status(), failure.getMessage(), List.of());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ProblemDetail invalid(MethodArgumentNotValidException failure) {
        var errors = failure.getBindingResult().getFieldErrors().stream()
                .map(e -> e.getField() + " " + e.getDefaultMessage()).toList();
        return problem(HttpStatus.BAD_REQUEST, "Check the request fields.", errors);
    }

    @ExceptionHandler({DataIntegrityViolationException.class, ConcurrencyFailureException.class})
    ProblemDetail conflict() {
        return problem(HttpStatus.CONFLICT, "Duplicate, referenced or concurrently modified record.", List.of());
    }

    @ExceptionHandler({org.springframework.http.converter.HttpMessageNotReadableException.class,
            org.springframework.beans.TypeMismatchException.class,
            org.springframework.web.method.annotation.HandlerMethodValidationException.class})
    ProblemDetail badInput() {
        return problem(HttpStatus.BAD_REQUEST, "Check JSON, identifiers, dates and query parameters.", List.of());
    }

    @ExceptionHandler(Exception.class)
    ProblemDetail unexpected(Exception failure) {
        if (failure instanceof ErrorResponse web && web.getStatusCode().is4xxClientError()) {
            return problem(web.getStatusCode(), "Request cannot be served.", List.of());
        }
        return problem(HttpStatus.INTERNAL_SERVER_ERROR, "Unable to complete the request.", List.of());
    }
}
