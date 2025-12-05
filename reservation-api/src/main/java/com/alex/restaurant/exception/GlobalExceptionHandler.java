package com.alex.restaurant.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // FIXED: Record for JSON response (compact, immutable)
    private record ErrorResponse(String message, LocalDateTime timestamp, String path) {
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(ResourceNotFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse(e.getMessage(), LocalDateTime.now(), "not-found"));
    }

    @ExceptionHandler(InvalidReservationException.class)
    public ResponseEntity<ErrorResponse> handleInvalid(InvalidReservationException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST) // FIXED: Explicit 400 for InvalidReservation
                .body(new ErrorResponse(e.getMessage(), LocalDateTime.now(), "invalid-reservation"));
    }

    @ExceptionHandler(DoubleBookingException.class)
    public ResponseEntity<ErrorResponse> handleConflict(DoubleBookingException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ErrorResponse(e.getMessage(), LocalDateTime.now(), "double-booking"));
    }

    // FIXED: Bean Validation errors (e.g., @NotNull)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException e) {
        FieldError error = e.getBindingResult().getFieldError();
        String message = error != null ? error.getDefaultMessage() : "Validation failed";
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ErrorResponse(message, LocalDateTime.now(), "validation"));
    }

    // FIXED: Catch any unhandled RuntimeException (fallback to prevent 500)
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ErrorResponse> handleRuntime(RuntimeException e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse("Unexpected error: " + e.getMessage(), LocalDateTime.now(), "runtime-error"));
    }
}