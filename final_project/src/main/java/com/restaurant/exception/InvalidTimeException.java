package com.restaurant.exception;

public class InvalidTimeException extends BusinessException {
    public InvalidTimeException(String message) {
        super(message);
    }
}