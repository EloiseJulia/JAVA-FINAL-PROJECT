// exception/ValidationException.java
package com.restaurant.reservationapi.exception;

public class ValidationException extends RuntimeException {
    public ValidationException(String message) {
        super(message);
    }
}