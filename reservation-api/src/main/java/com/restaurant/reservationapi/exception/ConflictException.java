// exception/ConflictException.java
package com.restaurant.reservationapi.exception;

public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}