package com.resturant.reservation_api.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

// 无效预订时间异常 (400)
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class InvalidReservationTimeException extends BusinessException {
    
    public InvalidReservationTimeException(String message) {
        super(message);
    }
    
    public InvalidReservationTimeException(String message, Throwable cause) {
        super(message, cause);
    }
}
