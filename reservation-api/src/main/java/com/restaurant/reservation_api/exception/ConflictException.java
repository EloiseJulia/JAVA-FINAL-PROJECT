package com.restaurant.reservation_api.exception;

/**
 * Exception thrown when a business rule constraint is violated
 * (e.g., double-booking, capacity exceeded, outside opening hours)
 */
public class ConflictException extends BusinessException {
    public ConflictException(String message) {
        super(message);
    }
}
