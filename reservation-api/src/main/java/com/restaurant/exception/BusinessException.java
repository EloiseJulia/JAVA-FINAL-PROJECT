package com.restaurant.exception;

/**
 * Base exception class for business logic errors.
 * All custom business exceptions should extend this class.
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }

    public BusinessException(String message, Throwable cause) {
        super(message, cause);
    }
}
