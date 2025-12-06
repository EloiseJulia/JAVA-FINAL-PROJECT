package com.restaurant.reservation_api.exception;

/**
 * Exception thrown when a requested resource (Customer, Restaurant,
 * Reservation, etc.) is not found.
 * Maps to HTTP 404 Not Found.
 */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }

    public ResourceNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
