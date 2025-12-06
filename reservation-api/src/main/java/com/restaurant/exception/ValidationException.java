package com.restaurant.exception;

/**
 * Exception thrown when input validation fails.
 * Results in HTTP 400 Bad Request response.
 */
public class ValidationException extends BusinessException {

    public ValidationException(String message) {
        super(message);
    }
}
