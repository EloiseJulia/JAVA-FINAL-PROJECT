// exception/ResourceNotFoundException.java
package com.restaurant.reservationapi.exception;

public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}