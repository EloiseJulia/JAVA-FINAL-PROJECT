package com.restaurant.reservation_api.exception;


public class ResourceNotFoundException extends BusinessException {
    
    public ResourceNotFoundException(String resourceName, Long id) {
        super(String.format("%s with id %d not found", resourceName, id));
    }
    
    public ResourceNotFoundException(String message) {
        super(message);
    }
}