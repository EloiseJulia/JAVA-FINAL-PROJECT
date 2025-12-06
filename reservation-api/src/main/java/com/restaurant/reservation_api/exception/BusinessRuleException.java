package com.restaurant.reservation_api.exception;

/**
 * Exception thrown when a business rule is violated (e.g., negative capacity,
 * invalid time range).
 * Maps to HTTP 400 Bad Request.
 */
public class BusinessRuleException extends RuntimeException {
    public BusinessRuleException(String message) {
        super(message);
    }

    public BusinessRuleException(String message, Throwable cause) {
        super(message, cause);
    }
}
