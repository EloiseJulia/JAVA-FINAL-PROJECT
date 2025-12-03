package com.restaurant.exception;

// Use this for business rules that result in a bad request (400)
public class BusinessRuleException extends RuntimeException {
    public BusinessRuleException(String message) {
        super(message);
    }
}
