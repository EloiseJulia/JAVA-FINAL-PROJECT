package com.resturant.reservation_api.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

// Capacity exceeded exception (400)
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class CapacityExceededException extends BusinessException {
    
    public CapacityExceededException(String message) {
        super(message);
    }
    
    public CapacityExceededException(int partySize, int tableCapacity) {
        super(String.format("Party size %d exceeds table capacity %d", partySize, tableCapacity));
    }
}
