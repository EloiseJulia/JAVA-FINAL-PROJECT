package com.restaurant.exception;

public class InvalidDateException extends BusinessException {
    public InvalidDateException(String message) {
        super(message);
    }
}