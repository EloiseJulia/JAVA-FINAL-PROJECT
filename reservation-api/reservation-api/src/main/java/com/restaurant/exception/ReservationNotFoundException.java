package com.restaurant.exception;

import org.springframework.http.HttpStatus;

public class ReservationNotFoundException extends BusinessException {
    public ReservationNotFoundException() {
        super("Reservation not found", HttpStatus.NOT_FOUND);
    }

    public ReservationNotFoundException(String message) {
        super(message, HttpStatus.NOT_FOUND);
    }
}