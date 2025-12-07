package com.restaurant.exception;

/**
 * Exception thrown when a business rule conflict occurs
 * (e.g., duplicate booking, invalid state transition)
 */
public class ConflictException extends BusinessException {
    
    public ConflictException(String message) {
        super(message);
    }
    
    public ConflictException(String message, Throwable cause) {
        super(message, cause);
    }
}

