package com.restaurant.reservation_api.exception;

/**
 * Thrown when a business rule is violated, e.g.:
 * • Double booking on the same table
 * • Booking in the past
 * • Guest count exceeds table capacity
 * • Booking outside restaurant opening hours
 * • Trying to cancel an already cancelled/completed reservation
 *
 * Mapped to HTTP 409 Conflict by GlobalExceptionHandler.
 */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}