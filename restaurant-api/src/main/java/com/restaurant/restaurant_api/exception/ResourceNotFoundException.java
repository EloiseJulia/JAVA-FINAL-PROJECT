package com.restaurant.restaurant_api.exception;

import com.restaurant.restaurant_api.exception.error.ErrorCodes;
import com.restaurant.restaurant_api.exception.error.ErrorMessages;
import org.springframework.http.HttpStatus;

/**
 * Exception thrown when a requested resource is not found
 */
public class ResourceNotFoundException extends BusinessException {

    public ResourceNotFoundException(String message) {
        super(message, HttpStatus.NOT_FOUND, ErrorCodes.RESOURCE_NOT_FOUND);
    }

    public ResourceNotFoundException(String message, String errorCode) {
        super(message, HttpStatus.NOT_FOUND, errorCode);
    }

    // Factory methods for common scenarios
    public static ResourceNotFoundException restaurantNotFound(Long restaurantId) {
        return new ResourceNotFoundException(
                String.format(ErrorMessages.RESTAURANT_NOT_FOUND, restaurantId));
    }

    public static ResourceNotFoundException restaurantNotFound(String name) {
        return new ResourceNotFoundException(
                String.format(ErrorMessages.RESTAURANT_NOT_FOUND_BY_NAME, name));
    }

    public static ResourceNotFoundException tableNotFound(Long tableId) {
        return new ResourceNotFoundException(
                String.format(ErrorMessages.TABLE_NOT_FOUND, tableId));
    }

    public static ResourceNotFoundException tableNotFoundByNumber(Integer tableNumber, Long restaurantId) {
        return new ResourceNotFoundException(
                String.format(ErrorMessages.TABLE_NOT_FOUND_BY_NUMBER, tableNumber, restaurantId));
    }

    public static ResourceNotFoundException customerNotFound(Long customerId) {
        return new ResourceNotFoundException(
                String.format(ErrorMessages.CUSTOMER_NOT_FOUND, customerId));
    }

    public static ResourceNotFoundException customerNotFoundByEmail(String email) {
        return new ResourceNotFoundException(
                String.format(ErrorMessages.CUSTOMER_NOT_FOUND_BY_EMAIL, email));
    }

    public static ResourceNotFoundException reservationNotFound(Long reservationId) {
        return new ResourceNotFoundException(
                String.format(ErrorMessages.RESERVATION_NOT_FOUND, reservationId));
    }

    public static ResourceNotFoundException reviewNotFound(Long reviewId) {
        return new ResourceNotFoundException(
                String.format(ErrorMessages.REVIEW_NOT_FOUND, reviewId));
    }

    public static ResourceNotFoundException userNotFound(Long userId) {
        return new ResourceNotFoundException(
                String.format(ErrorMessages.USER_NOT_FOUND, userId));
    }

    public static ResourceNotFoundException userNotFoundByUsername(String username) {
        return new ResourceNotFoundException(
                String.format(ErrorMessages.USER_NOT_FOUND_BY_USERNAME, username));
    }
}