package com.restaurant.reservation_api.exception;

import com.restaurant.reservation_api.dto.response.ErrorResponse;
import com.restaurant.reservation_api.util.Constants;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import jakarta.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleResourceNotFoundException(
            ResourceNotFoundException ex, HttpServletRequest request) {
        ErrorResponse errorResponse = createErrorResponse(
            HttpStatus.NOT_FOUND, 
            "Resource Not Found",
            ex.getMessage(),
            request.getRequestURI()
        );
        return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
    }
    
    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ErrorResponse> handleConflictException(
            ConflictException ex, HttpServletRequest request) {
        ErrorResponse errorResponse = createErrorResponse(
            HttpStatus.CONFLICT,
            "Conflict",
            ex.getMessage(),
            request.getRequestURI()
        );
        return new ResponseEntity<>(errorResponse, HttpStatus.CONFLICT);
    }
    
    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(
            ValidationException ex, HttpServletRequest request) {
        ErrorResponse errorResponse = createErrorResponse(
            HttpStatus.BAD_REQUEST,
            "Validation Failed",
            ex.getMessage(),
            request.getRequestURI()
        );
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }
    
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> handleBusinessException(
            BusinessException ex, HttpServletRequest request) {
        ErrorResponse errorResponse = createErrorResponse(
            HttpStatus.BAD_REQUEST,
            "Business Error",
            ex.getMessage(),
            request.getRequestURI()
        );
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }
    
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationExceptions(
            MethodArgumentNotValidException ex, HttpServletRequest request) {
        
        Map<String, String> fieldErrors = extractFieldErrors(ex);
        String errorMessage = buildValidationErrorMessage(fieldErrors);
        
        ErrorResponse errorResponse = createErrorResponse(
            HttpStatus.BAD_REQUEST,
            "Validation Error",
            errorMessage,
            request.getRequestURI()
        );
        
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    private Map<String, String> extractFieldErrors(MethodArgumentNotValidException ex) {
        Map<String, String> fieldErrors = new HashMap<>();
        
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            fieldErrors.put(fieldName, errorMessage);
        });
        
        return fieldErrors;
    }

    private String buildValidationErrorMessage(Map<String, String> fieldErrors) {
        StringBuilder errorMessageBuilder = new StringBuilder("Validation failed: ");
        int errorCount = fieldErrors.size();
        
        if (errorCount == Constants.SINGLE_ERROR_THRESHOLD) {
            appendSingleError(fieldErrors, errorMessageBuilder);
        } else {
            appendMultipleErrors(fieldErrors, errorMessageBuilder, errorCount);
        }
        
        return errorMessageBuilder.toString();
    }

    private void appendSingleError(Map<String, String> fieldErrors, StringBuilder builder) {
        Map.Entry<String, String> entry = fieldErrors.entrySet().iterator().next();
        builder.append("Field '")
            .append(entry.getKey())
            .append("' ")
            .append(entry.getValue().toLowerCase());
    }

    private void appendMultipleErrors(Map<String, String> fieldErrors, 
                                    StringBuilder builder, int errorCount) {
        builder.append(errorCount).append(" errors found: ");
        int i = 1;
        
        for (Map.Entry<String, String> entry : fieldErrors.entrySet()) {
            builder.append(entry.getKey())
                .append(" (")
                .append(entry.getValue().toLowerCase())
                .append(")");
            
            if (i < errorCount) {
                builder.append(", ");
            }
            i++;
        }
    }
    
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGlobalException(
            Exception ex, HttpServletRequest request) {
        ErrorResponse errorResponse = createErrorResponse(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "Internal Server Error",
            "An unexpected error occurred",
            request.getRequestURI()
        );
        return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }
    
    private ErrorResponse createErrorResponse(HttpStatus status, 
                                              String error, 
                                              String message, 
                                              String path) {
        ErrorResponse errorResponse = new ErrorResponse();
        errorResponse.setStatus(status.value());
        errorResponse.setError(error);
        errorResponse.setMessage(message);
        errorResponse.setPath(path);
        return errorResponse;
    }
}