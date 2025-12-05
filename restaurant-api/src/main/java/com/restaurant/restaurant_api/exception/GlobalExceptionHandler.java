package com.restaurant.restaurant_api.exception;

import com.restaurant.restaurant_api.exception.error.*;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

        private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

        // Handle BusinessException and its subclasses
        @ExceptionHandler(BusinessException.class)
        public ResponseEntity<ErrorResponse> handleBusinessException(
                        BusinessException ex, HttpServletRequest request) {

                logger.warn("Business error [{}]: {}", ex.getErrorCode(), ex.getMessage());

                ErrorResponse errorResponse = new ErrorResponse(
                                ex.getStatus().value(),
                                ex.getStatus().getReasonPhrase(),
                                ex.getErrorCode(),
                                ex.getMessage(),
                                request.getRequestURI());

                // Add field errors if present (for ValidationException)
                if (ex instanceof ValidationException validationEx &&
                                validationEx.getFieldErrors() != null) {
                        errorResponse.setFieldErrors(validationEx.getFieldErrors());
                }

                return new ResponseEntity<>(errorResponse, ex.getStatus());
        }

        // Handle validation errors from @Valid
        @ExceptionHandler(MethodArgumentNotValidException.class)
        public ResponseEntity<ErrorResponse> handleMethodArgumentNotValid(
                        MethodArgumentNotValidException ex, HttpServletRequest request) {

                logger.warn("Validation failed for request: {}", request.getRequestURI());

                Map<String, String> fieldErrors = new HashMap<>();
                ex.getBindingResult().getAllErrors().forEach(error -> {
                        String fieldName = ((org.springframework.validation.FieldError) error).getField();
                        String errorMessage = error.getDefaultMessage();
                        fieldErrors.put(fieldName, errorMessage);
                });

                ErrorResponse errorResponse = new ErrorResponse(
                                HttpStatus.BAD_REQUEST.value(),
                                HttpStatus.BAD_REQUEST.getReasonPhrase(),
                                ErrorCodes.VALIDATION_ERROR,
                                "Validation failed for one or more fields",
                                request.getRequestURI(),
                                fieldErrors);

                return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
        }

        // Handle all other exceptions
        @ExceptionHandler(Exception.class)
        public ResponseEntity<ErrorResponse> handleGenericException(
                        Exception ex, HttpServletRequest request) {

                logger.error("Unhandled exception: {}", ex.getMessage(), ex);

                ErrorResponse errorResponse = new ErrorResponse(
                                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                                HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase(),
                                ErrorCodes.INTERNAL_SERVER_ERROR,
                                "An unexpected error occurred",
                                request.getRequestURI());

                // Only include debug message in development
                if (isDevelopmentEnvironment()) {
                        errorResponse.setDebugMessage(ex.getMessage());
                }

                return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
        }

        private boolean isDevelopmentEnvironment() {
                // Implement based on your environment configuration
                return true;
        }
}