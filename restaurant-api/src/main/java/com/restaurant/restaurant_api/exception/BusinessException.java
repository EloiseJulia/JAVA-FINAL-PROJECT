package com.restaurant.restaurant_api.exception;

import com.restaurant.restaurant_api.exception.error.ErrorCodes;
import org.springframework.http.HttpStatus;

/**
 * Base exception for all business-related errors
 */
public class BusinessException extends RuntimeException {

    private final HttpStatus status;
    private final String errorCode;

    public BusinessException(String message) {
        this(message, HttpStatus.BAD_REQUEST, ErrorCodes.BUSINESS_ERROR);
    }

    public BusinessException(String message, HttpStatus status) {
        this(message, status, ErrorCodes.BUSINESS_ERROR);
    }

    public BusinessException(String message, HttpStatus status, String errorCode) {
        super(message);
        this.status = status;
        this.errorCode = errorCode;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getErrorCode() {
        return errorCode;
    }
}