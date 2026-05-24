package com.hospigo.appointment.api;

import com.hospigo.appointment.application.AppointmentNotFoundException;
import com.hospigo.appointment.application.BookingConflictException;
import com.hospigo.common.web.ApiError;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(basePackages = "com.hospigo.appointment")
public class AppointmentExceptionHandler {
    @ExceptionHandler(AppointmentNotFoundException.class)
    public ResponseEntity<ApiError> notFound(AppointmentNotFoundException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiError.of(request.getRequestURI(), "APPOINTMENT_NOT_FOUND", ex.getMessage(), requestId()));
    }

    @ExceptionHandler(BookingConflictException.class)
    public ResponseEntity<ApiError> conflict(BookingConflictException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ApiError.of(request.getRequestURI(), "BOOKING_CONFLICT", ex.getMessage(), requestId()));
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ApiError> illegalState(IllegalStateException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ApiError.of(request.getRequestURI(), "INVALID_STATE_TRANSITION", ex.getMessage(), requestId()));
    }

    private String requestId() {
        return MDC.get("traceId");
    }
}
