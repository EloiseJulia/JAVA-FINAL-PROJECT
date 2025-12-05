package com.alex.restaurant.exception;

public class DoubleBookingException extends BusinessException {
    public DoubleBookingException(String message) {
        super(message);
    }
}