package com.restaurant.exception;

/**
 * Exception thrown when a business rule conflict occurs.
 * Examples: double-booking, invalid status transition.
 * Results in HTTP 409 Conflict response.
 */
public class ConflictException extends BusinessException {

    public ConflictException(String message) {
        super(message);
    }
}

