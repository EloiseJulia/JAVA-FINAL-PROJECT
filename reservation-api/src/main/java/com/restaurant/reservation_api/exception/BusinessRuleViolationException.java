package com.restaurant.reservation_api.exception;

public class BusinessRuleViolationException extends RuntimeException {
    // business rule error
    public BusinessRuleViolationException(String message) {
        super(message);
    }
}
