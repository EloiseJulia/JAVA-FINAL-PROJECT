package com.restaurant.reservation_api.exception;


public class ConflictException extends RuntimeException {
    
    private static final String DEFAULT_MESSAGE = "Conflict occurred";
    
    public ConflictException(String message) {
        super(message);
    }
    
    public ConflictException(String message, Throwable cause) {
        super(message, cause);
    }
    
    // Factory methods for specific conflicts
    public static ConflictException forDoubleBooking() {
        return new ConflictException(
            "The selected table is already booked for the requested time slot"
        );
    }
    
    public static ConflictException forEmailAlreadyExists(String email) {
        return new ConflictException(
            String.format("Email address already registered: %s", email)
        );
    }
    
    public static ConflictException forInvalidStatusTransition() {
        return new ConflictException(
            "Invalid status transition for reservation"
        );
    }
    
    public static ConflictException forPastReservationCancellation() {
        return new ConflictException(
            "Cannot cancel a completed or past reservation"
        );
    }
}