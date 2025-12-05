package com.restaurant.reservation_api.exception;

public class ResourceNotFoundException extends BusinessException {
    
    public ResourceNotFoundException(String message) {
        super(message);
    }
    
    public ResourceNotFoundException(String resourceName, Long id) {
        super(resourceName + " with id " + id + " not found");
    }
    
    public ResourceNotFoundException(String resourceName, Integer id) {
        super(resourceName + " with id " + id + " not found");
    }
    
    public ResourceNotFoundException(String resourceName, String identifier) {
        super(resourceName + " with identifier " + identifier + " not found");
    }
}