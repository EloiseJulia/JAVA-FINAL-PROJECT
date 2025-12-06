package com.restaurant.exception;

import org.springframework.http.HttpStatus;

public class TableNotFoundException extends BusinessException {
    public TableNotFoundException() {
        super("Table not found", HttpStatus.NOT_FOUND);
    }

    public TableNotFoundException(String message) {
        super(message, HttpStatus.NOT_FOUND);
    }
}