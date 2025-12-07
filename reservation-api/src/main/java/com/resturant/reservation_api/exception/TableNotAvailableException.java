package com.resturant.reservation_api.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.time.LocalDateTime;

// Table not available exception (409)
@ResponseStatus(HttpStatus.CONFLICT)
public class TableNotAvailableException extends ConflictException {
    
    public TableNotAvailableException(String message) {
        super(message);
    }
    
    public TableNotAvailableException(Long tableId, LocalDateTime time) {
        super(String.format("Table %d is not available at %s", tableId, time));
    }
    
    public TableNotAvailableException(Long tableId, LocalDateTime startTime, LocalDateTime endTime) {
        super(String.format("Table %d is not available between %s and %s", 
            tableId, startTime, endTime));
    }
}
