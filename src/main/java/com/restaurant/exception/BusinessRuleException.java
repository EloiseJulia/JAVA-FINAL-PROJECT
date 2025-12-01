// src/main/java/com/restaurant/exception/BusinessRuleException.java
package com.restaurant.exception;

public class BusinessRuleException extends RuntimeException {
    public BusinessRuleException(String message) {
        super(message);
    }
}