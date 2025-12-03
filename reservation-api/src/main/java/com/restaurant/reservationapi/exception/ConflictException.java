package com.restaurant.reservationapi.exception;

// 对应 HTTP 409 Conflict (业务规则冲突)
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }

    public ConflictException(String message, Throwable cause) {
        super(message, cause);
    }
}