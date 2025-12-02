package com.restaurant.exception;

public class InvalidCancellationException extends BusinessException {
    public InvalidCancellationException(String message) {
        super(message);
    }
}