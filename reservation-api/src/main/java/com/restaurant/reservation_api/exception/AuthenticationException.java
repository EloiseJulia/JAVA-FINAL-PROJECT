package com.restaurant.reservation_api.exception;

public class AuthenticationException extends BusinessException {
    public AuthenticationException(String message) {
        super(message);
    }
}