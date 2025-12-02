package com.restaurant.reservation.exception;

// 用于抛出所有业务规则/数据校验失败的 400 错误
public class ValidationException extends RuntimeException {

    public ValidationException(String message) {
        super(message);
    }
}