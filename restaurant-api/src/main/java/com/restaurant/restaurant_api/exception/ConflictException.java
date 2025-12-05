package com.restaurant.restaurant_api.exception;

import com.restaurant.restaurant_api.exception.error.ErrorCodes;
import com.restaurant.restaurant_api.exception.error.ErrorMessages;
import org.springframework.http.HttpStatus;

/**
 * Exception thrown when there's a conflict with the current state of the
 * resource
 */
public class ConflictException extends BusinessException {

    public ConflictException(String message) {
        super(message, HttpStatus.CONFLICT, ErrorCodes.CONFLICT_ERROR);
    }

    public ConflictException(String message, String errorCode) {
        super(message, HttpStatus.CONFLICT, errorCode);
    }

    // Factory methods for common conflict scenarios
    public static ConflictException doubleBooking() {
        return new ConflictException(
                ErrorMessages.DOUBLE_BOOKING,
                ErrorCodes.DOUBLE_BOOKING);
    }

    public static ConflictException duplicateEmail(String email) {
        return new ConflictException(
                String.format(ErrorMessages.DUPLICATE_EMAIL, email),
                ErrorCodes.DUPLICATE_ENTRY);
    }

    public static ConflictException duplicateReview() {
        return new ConflictException(
                ErrorMessages.DUPLICATE_REVIEW,
                ErrorCodes.DUPLICATE_REVIEW);
    }

    public static ConflictException duplicateEntry(String entity, String field, String value) {
        return new ConflictException(
                String.format("%s with %s '%s' already exists", entity, field, value),
                ErrorCodes.DUPLICATE_ENTRY);
    }

    public static ConflictException dataIntegrityViolation() {
        return new ConflictException(
                ErrorMessages.DATA_INTEGRITY_VIOLATION,
                ErrorCodes.DATA_INTEGRITY_VIOLATION);
    }

    public static ConflictException foreignKeyViolation() {
        return new ConflictException(
                ErrorMessages.FOREIGN_KEY_VIOLATION,
                ErrorCodes.FOREIGN_KEY_VIOLATION);
    }

    public static ConflictException cannotDeleteWithActiveReservations(String entityType) {
        return new ConflictException(
                String.format(ErrorMessages.CANNOT_DELETE_WITH_ACTIVE_RESERVATIONS, entityType),
                ErrorCodes.CONFLICT_ERROR);
    }
}