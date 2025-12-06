package com.restaurant.exception;

import org.springframework.http.HttpStatus;

public class RestaurantNotFoundException extends BusinessException {
    public RestaurantNotFoundException() {
        super("Restaurant not found", HttpStatus.NOT_FOUND);
    }

    public RestaurantNotFoundException(String message) {
        super(message, HttpStatus.NOT_FOUND);
    }
}