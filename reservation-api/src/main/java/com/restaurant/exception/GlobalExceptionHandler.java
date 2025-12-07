package com.restaurant.exception;

import com.restaurant.dto.response.ErrorResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {
    
    // Error constants
    private static final String ERROR_RESOURCE_NOT_FOUND = "Resource not found: {}";
    private static final String ERROR_VALIDATION = "Validation error: {}";
    private static final String ERROR_CONFLICT = "Conflict: {}";
    private static final String ERROR_VALIDATION_ERRORS = "Validation errors: {}";
    private static final String ERROR_UNEXPECTED_ERROR = "Unexpected error occurred";
    
    private static final String ERROR_TITLE_NOT_FOUND = "Not Found";
    private static final String ERROR_TITLE_BAD_REQUEST = "Bad Request";
    private static final String ERROR_TITLE_CONFLICT = "Conflict";
    private static final String ERROR_TITLE_VALIDATION_FAILED = "Validation Failed";
    private static final String ERROR_TITLE_INTERNAL_SERVER_ERROR = "Internal Server Error";
    
    private static final String ERROR_MESSAGE_VALIDATION_FAILED = "Input validation failed";
    private static final String ERROR_MESSAGE_UNEXPECTED_ERROR = "An unexpected error occurred";
    
    private static final String URI_PREFIX = "uri=";
    private static final int URI_PREFIX_LENGTH = 4;
    
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleResourceNotFound(
            ResourceNotFoundException ex, WebRequest request) {
        log.warn(ERROR_RESOURCE_NOT_FOUND, ex.getMessage());
        
        ErrorResponse error = ErrorResponse.builder()
            .timestamp(LocalDateTime.now())
            .status(HttpStatus.NOT_FOUND.value())
            .error(ERROR_TITLE_NOT_FOUND)
            .message(ex.getMessage())
            .path(getRequestPath(request))
            .build();
        
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }
    
    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(
            ValidationException ex, WebRequest request) {
        log.warn(ERROR_VALIDATION, ex.getMessage());
        
        ErrorResponse error = ErrorResponse.builder()
            .timestamp(LocalDateTime.now())
            .status(HttpStatus.BAD_REQUEST.value())
            .error(ERROR_TITLE_BAD_REQUEST)
            .message(ex.getMessage())
            .path(getRequestPath(request))
            .build();
        
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }
    
    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ErrorResponse> handleConflictException(
            ConflictException ex, WebRequest request) {
        log.warn(ERROR_CONFLICT, ex.getMessage());
        
        ErrorResponse error = ErrorResponse.builder()
            .timestamp(LocalDateTime.now())
            .status(HttpStatus.CONFLICT.value())
            .error(ERROR_TITLE_CONFLICT)
            .message(ex.getMessage())
            .path(getRequestPath(request))
            .build();
        
        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }
    
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationErrors(
            MethodArgumentNotValidException ex, WebRequest request) {
        log.warn(ERROR_VALIDATION_ERRORS, ex.getMessage());
        
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });
        
        ErrorResponse error = ErrorResponse.builder()
            .timestamp(LocalDateTime.now())
            .status(HttpStatus.BAD_REQUEST.value())
            .error(ERROR_TITLE_VALIDATION_FAILED)
            .message(ERROR_MESSAGE_VALIDATION_FAILED)
            .path(getRequestPath(request))
            .validationErrors(errors)
            .build();
        
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }
    
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(
            Exception ex, WebRequest request) {
        log.error(ERROR_UNEXPECTED_ERROR, ex);
        
        ErrorResponse error = ErrorResponse.builder()
            .timestamp(LocalDateTime.now())
            .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
            .error(ERROR_TITLE_INTERNAL_SERVER_ERROR)
            .message(ERROR_MESSAGE_UNEXPECTED_ERROR)
            .path(getRequestPath(request))
            .build();
        
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }
    
    private String getRequestPath(WebRequest request) {
        String description = request.getDescription(false);
        if (description.startsWith(URI_PREFIX)) {
            return description.substring(URI_PREFIX_LENGTH);
        }
        return description;
    }
}