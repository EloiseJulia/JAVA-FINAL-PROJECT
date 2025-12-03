package com.restaurant.reservation_api.exception;

/**
 * Thrown when a requested entity (Restaurant, Customer, Table, Reservation, …)
 * cannot be found in the database.
 * Mapped to HTTP 404 Not Found by GlobalExceptionHandler.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
