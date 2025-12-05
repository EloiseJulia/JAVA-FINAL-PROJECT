package com.alex.restaurant.exception;

public class InvalidReservationException extends BusinessException {
    public InvalidReservationException(String message) {
        super(message);
    }
}