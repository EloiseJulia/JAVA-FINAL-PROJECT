package com.restaurant.reservation_api.exception;

/**
 * Exception thrown when input validation fails (e.g., invalid email format,
 * empty name, out-of-range values).
 * Maps to HTTP 400 Bad Request.
 */
public class ValidationException extends RuntimeException {
    public ValidationException(String message) {
        super(message);
    }

    public ValidationException(String message, Throwable cause) {
        super(message, cause);
    }
}
