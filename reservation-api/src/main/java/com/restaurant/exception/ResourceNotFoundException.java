package com.restaurant.exception;

public class ResourceNotFoundException extends BusinessException {
    public ResourceNotFoundException(String resourceName, Long id) {
        super(String.format("%s with ID %d not found", resourceName, id));
    }

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
