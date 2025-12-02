package com.restaurant.reservation_api.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST) // 自动返回 400 状态码
public class ValidationException extends RuntimeException {
    public ValidationException(String message) {
        super(message);
    }
}