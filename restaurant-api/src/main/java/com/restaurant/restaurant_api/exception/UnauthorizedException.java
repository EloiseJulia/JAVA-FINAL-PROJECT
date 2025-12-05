package com.restaurant.restaurant_api.exception;

import com.restaurant.restaurant_api.exception.error.ErrorCodes;
import com.restaurant.restaurant_api.exception.error.ErrorMessages;
import org.springframework.http.HttpStatus;

/**
 * Exception thrown when user is not authenticated or authorized
 */
public class UnauthorizedException extends BusinessException {

    public UnauthorizedException(String message) {
        super(message, HttpStatus.UNAUTHORIZED, ErrorCodes.UNAUTHORIZED);
    }

    public UnauthorizedException(String message, String errorCode) {
        super(message, HttpStatus.UNAUTHORIZED, errorCode);
    }

    public static UnauthorizedException invalidCredentials() {
        return new UnauthorizedException(
                ErrorMessages.INVALID_CREDENTIALS,
                ErrorCodes.INVALID_CREDENTIALS);
    }

    public static UnauthorizedException tokenExpired() {
        return new UnauthorizedException(
                ErrorMessages.TOKEN_EXPIRED,
                ErrorCodes.TOKEN_EXPIRED);
    }

    public static UnauthorizedException invalidToken() {
        return new UnauthorizedException(
                ErrorMessages.INVALID_TOKEN,
                ErrorCodes.INVALID_TOKEN);
    }
}