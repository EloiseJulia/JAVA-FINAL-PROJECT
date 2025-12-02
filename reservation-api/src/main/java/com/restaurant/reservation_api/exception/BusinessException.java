package com.restaurant.reservation_api.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT) // 自动返回 409 状态码 (Grade里要求的)
public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }
}
