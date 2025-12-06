package com.restaurant.reservationapi.exception;

/**
 * Thrown when a requested resource (Restaurant, Customer, Table, Reservation, etc.)
 * cannot be found in the system.
 */
public class ResourceNotFoundException extends BusinessException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}