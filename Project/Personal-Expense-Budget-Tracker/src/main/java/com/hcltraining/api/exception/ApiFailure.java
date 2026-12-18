package com.hcltraining.api.exception;

import org.springframework.http.HttpStatus;

// Messages here are safe to return to the caller. SQL and exception details stay private.
public class ApiFailure extends RuntimeException {
    private final HttpStatus status;

    public ApiFailure(HttpStatus status, String detail) {
        super(detail);
        this.status = status;
    }

    public HttpStatus status() { return status; }

    public static ApiFailure missing(String name) {
        return new ApiFailure(HttpStatus.NOT_FOUND, name + " not found.");
    }

    public static ApiFailure conflict(String detail) {
        return new ApiFailure(HttpStatus.CONFLICT, detail);
    }
}
