package com.resturant.reservation_api.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

// Conflict exception base class (409)
@ResponseStatus(HttpStatus.CONFLICT)
public class ConflictException extends BusinessException {
    
    public ConflictException(String message) {
        super(message);
    }
    
    public ConflictException(String message, Throwable cause) {
        super(message, cause);
    }
}
