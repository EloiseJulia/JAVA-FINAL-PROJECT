package com.restaurant.restaurant_api.exception;

import com.restaurant.restaurant_api.exception.error.ErrorCodes;
import com.restaurant.restaurant_api.exception.error.ErrorMessages;
import org.springframework.http.HttpStatus;

/**
 * Exception thrown when user doesn't have permission to access a resource
 */
public class ForbiddenException extends BusinessException {

    public ForbiddenException(String message) {
        super(message, HttpStatus.FORBIDDEN, ErrorCodes.FORBIDDEN);
    }

    public ForbiddenException(String message, String errorCode) {
        super(message, HttpStatus.FORBIDDEN, errorCode);
    }

    public static ForbiddenException insufficientPermissions() {
        return new ForbiddenException(
                ErrorMessages.INSUFFICIENT_PERMISSIONS,
                ErrorCodes.INSUFFICIENT_PERMISSIONS);
    }

    public static ForbiddenException roleRequired(String role) {
        return new ForbiddenException(
                String.format(ErrorMessages.ROLE_REQUIRED, role),
                ErrorCodes.FORBIDDEN);
    }
}