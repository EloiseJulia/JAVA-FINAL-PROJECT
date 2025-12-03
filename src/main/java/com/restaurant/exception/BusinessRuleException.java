package com.restaurant.exception;

public class BusinessRuleException extends ReservationException {
    
    public BusinessRuleException(String message) {
        super(message);
    }
    
    public BusinessRuleException(String ruleName, String details) {
        super(String.format("Business rule violation: %s - %s", ruleName, details));
    }
}
