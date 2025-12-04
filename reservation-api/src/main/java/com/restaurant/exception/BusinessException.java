package com.restaurant.exception;

/**
 * Base exception for all business-related errors.
 * This is the parent class for all custom business exceptions.
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }

    public BusinessException(String message, Throwable cause) {
        super(message, cause);
    }
}

