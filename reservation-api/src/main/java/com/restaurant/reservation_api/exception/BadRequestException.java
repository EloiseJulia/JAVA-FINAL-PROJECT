package com.restaurant.reservation_api.exception;


public class BadRequestException extends RuntimeException {
    
    private static final String DEFAULT_MESSAGE = "Bad request";
    
    public BadRequestException(String message) {
        super(message);
    }
    
    public BadRequestException(String message, Throwable cause) {
        super(message, cause);
    }
    
    // Factory methods for specific bad requests
    public static BadRequestException forInvalidNumberOfGuests(Integer guests, Integer capacity) {
        return new BadRequestException(
            String.format("Number of guests (%d) exceeds table capacity (%d)", guests, capacity)
        );
    }
    
    public static BadRequestException forPastReservation() {
        return new BadRequestException(
            "Cannot make reservations in the past"
        );
    }
    
    public static BadRequestException forOutsideOpeningHours() {
        return new BadRequestException(
            "Reservation time is outside restaurant opening hours"
        );
    }
    
    public static BadRequestException forInvalidTimeSlot() {
        return new BadRequestException(
            "Invalid reservation time slot"
        );
    }
}