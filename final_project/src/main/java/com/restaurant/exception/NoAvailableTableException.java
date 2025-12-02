package com.restaurant.exception;

public class NoAvailableTableException extends BusinessException {
    public NoAvailableTableException(String message) {
        super(message);
    }
}