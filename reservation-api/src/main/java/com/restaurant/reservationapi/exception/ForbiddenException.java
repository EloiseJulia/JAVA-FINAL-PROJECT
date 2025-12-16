package com.restaurant.reservationapi.exception;

/**
 * Thrown when a user tries to access a resource they don't own or don't have
 * permission for.
 */
public class ForbiddenException extends RuntimeException {

    public ForbiddenException(String message) {
        super(message);
    }
}


