package com.restaurant.reservation_api.exception;

/**
 * Exception thrown when a reservation conflicts with an existing reservation
 * (i.e., the requested time slot is already booked for the selected table(s)).
 * Maps to HTTP 409 Conflict.
 */
public class ReservationConflictException extends RuntimeException {
    public ReservationConflictException(String message) {
        super(message);
    }

    public ReservationConflictException(String message, Throwable cause) {
        super(message, cause);
    }
}
