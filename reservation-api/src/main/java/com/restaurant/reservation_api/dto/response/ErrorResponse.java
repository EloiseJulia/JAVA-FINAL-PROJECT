package com.restaurant.reservation_api.dto.response;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Standardized error response DTO.
 * Consistent API design: all errors follow same structure.
 */
public class ErrorResponse {
    
    private final LocalDateTime timestamp;
    private final int statusCode;
    private final String error;
    private final String message;
    private final String path;
    private final List<String> details;
    
    public ErrorResponse(int statusCode, String error, String message, String path) {
        this.timestamp = LocalDateTime.now();
        this.statusCode = statusCode;
        this.error = error;
        this.message = message;
        this.path = path;
        this.details = null;
    }
    
    public ErrorResponse(int statusCode, String error, String message, 
                        String path, List<String> details) {
        this.timestamp = LocalDateTime.now();
        this.statusCode = statusCode;
        this.error = error;
        this.message = message;
        this.path = path;
        this.details = details;
    }
    
    // Getters only (immutable)
    public LocalDateTime getTimestamp() { return timestamp; }
    
    public int getStatusCode() { return statusCode; }
    
    public String getError() { return error; }
    
    public String getMessage() { return message; }
    
    public String getPath() { return path; }
    
    public List<String> getDetails() { return details; }
    
    // Factory methods for common errors
    public static ErrorResponse badRequest(String message, String path) {
        return new ErrorResponse(400, "Bad Request", message, path);
    }
    
    public static ErrorResponse notFound(String message, String path) {
        return new ErrorResponse(404, "Not Found", message, path);
    }
    
    public static ErrorResponse conflict(String message, String path) {
        return new ErrorResponse(409, "Conflict", message, path);
    }
    
    public static ErrorResponse validationError(String message, String path, List<String> details) {
        return new ErrorResponse(400, "Validation Error", message, path, details);
    }
}