package com.hospigo.common.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import java.time.OffsetDateTime;
import java.util.List;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException ex, HttpServletRequest request) {
        List<ApiError.FieldViolation> violations = ex.getBindingResult()
                .getAllErrors()
                .stream()
                .map(error -> new ApiError.FieldViolation(fieldName(error), error.getDefaultMessage()))
                .toList();

        return ResponseEntity.badRequest().body(new ApiError(
                OffsetDateTime.now(),
                request.getRequestURI(),
                "VALIDATION_FAILED",
                "Request validation failed",
                requestId(),
                violations
        ));
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiError> handleConstraintViolation(ConstraintViolationException ex, HttpServletRequest request) {
        List<ApiError.FieldViolation> violations = ex.getConstraintViolations()
                .stream()
                .map(violation -> new ApiError.FieldViolation(violation.getPropertyPath().toString(), violation.getMessage()))
                .toList();

        return ResponseEntity.badRequest().body(new ApiError(
                OffsetDateTime.now(),
                request.getRequestURI(),
                "VALIDATION_FAILED",
                "Request validation failed",
                requestId(),
                violations
        ));
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ApiError> handleRuntime(RuntimeException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiError.of(request.getRequestURI(), "INTERNAL_ERROR", "Unexpected server error", requestId()));
    }

    private String fieldName(Object error) {
        if (error instanceof FieldError fieldError) {
            return fieldError.getField();
        }
        return error.toString();
    }

    private String requestId() {
        return MDC.get("traceId");
    }
}
