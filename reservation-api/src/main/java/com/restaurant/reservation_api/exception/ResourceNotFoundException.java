package com.restaurant.reservation_api.exception;

public class ResourceNotFoundException extends RuntimeException {
    //  resource not found
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
