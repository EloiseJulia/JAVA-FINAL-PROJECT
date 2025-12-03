package com.restaurant.exception;

public class ReservationConflictException extends ReservationException {
    
    public ReservationConflictException(String message) {
        super(message);
    }
    
    public ReservationConflictException(Long tableId, String date, String time) {
        super(String.format("Table %d is already reserved for %s at %s", tableId, date, time));
    }
}
