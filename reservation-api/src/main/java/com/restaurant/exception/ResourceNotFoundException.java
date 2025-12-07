package com.restaurant.exception;

public class ResourceNotFoundException extends BusinessException {
    
    // Error message templates
    private static final String ERROR_WITH_ID_TEMPLATE = "%s with id %d not found";
    private static final String ERROR_WITH_IDENTIFIER_TEMPLATE = "%s with identifier '%s' not found";
    
    public ResourceNotFoundException(String resourceName, Long id) {
        super(String.format(ERROR_WITH_ID_TEMPLATE, resourceName, id));
    }
    
    public ResourceNotFoundException(String resourceName, String identifier) {
        super(String.format(ERROR_WITH_IDENTIFIER_TEMPLATE, resourceName, identifier));
    }
    
    public ResourceNotFoundException(String message) {
        super(message);
    }
}