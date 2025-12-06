package com.restaurant.exception;

import org.springframework.http.HttpStatus;

public class CustomerNotFoundException extends BusinessException {
    public CustomerNotFoundException() {
        super("Customer not found", HttpStatus.NOT_FOUND);
    }

    public CustomerNotFoundException(String message) {
        super(message, HttpStatus.NOT_FOUND);
    }
}