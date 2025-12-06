package com.restaurant.exception;

import org.springframework.http.HttpStatus;

public class InvalidReservationException extends BusinessException {
    public InvalidReservationException(String message) {
        super(message, HttpStatus.BAD_REQUEST);
    }

    public InvalidReservationException(String message, HttpStatus status) {
        super(message, status);
    }
}