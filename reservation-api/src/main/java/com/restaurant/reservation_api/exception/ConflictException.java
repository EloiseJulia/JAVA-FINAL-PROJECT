// 路径：com/restaurant/reservation_api/exception/ConflictException.java
package com.restaurant.reservation_api.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT) // 对应HTTP 409状态码
public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}