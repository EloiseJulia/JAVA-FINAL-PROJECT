package com.restaurant.exception;

/**
 * Exception thrown when there's a business rule conflict.
 * Examples: double-booking, trying to cancel a completed reservation.
 * Results in HTTP 409 Conflict response.
 */
public class ConflictException extends BusinessException {

    public ConflictException(String message) {
        super(message);
    }
}
