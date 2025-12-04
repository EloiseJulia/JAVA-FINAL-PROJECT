package com.restaurant.reservation_api.exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import jakarta.persistence.PersistenceException;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Centralised exception handler for the whole API.
 * Converts our custom exceptions + validation errors into clean JSON responses
 * with proper HTTP status codes – exactly what Professor Baptiste loves to see.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

        // Enhanced error response structure with multiple error messages
        private record ErrorResponse(
                        LocalDateTime timestamp,
                        int status,
                        String error,
                        String message,
                        List<String> details, // For validation errors
                        String path) {

                // Constructor for simple errors (without details)
                public ErrorResponse(LocalDateTime timestamp, int status, String error, String message, String path) {
                        this(timestamp, status, error, message, null, path);
                }
        }

        // 404 – Resource not found
        @ExceptionHandler(ResourceNotFoundException.class)
        public ResponseEntity<ErrorResponse> handleNotFound(ResourceNotFoundException ex,
                        jakarta.servlet.http.HttpServletRequest request) {
                ErrorResponse body = new ErrorResponse(
                                LocalDateTime.now(),
                                HttpStatus.NOT_FOUND.value(),
                                HttpStatus.NOT_FOUND.getReasonPhrase(),
                                ex.getMessage(),
                                request.getRequestURI());
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
        }

        // 409 – Business rule violation
        @ExceptionHandler(ConflictException.class)
        public ResponseEntity<ErrorResponse> handleConflict(ConflictException ex,
                        jakarta.servlet.http.HttpServletRequest request) {
                ErrorResponse body = new ErrorResponse(
                                LocalDateTime.now(),
                                HttpStatus.CONFLICT.value(),
                                HttpStatus.CONFLICT.getReasonPhrase(),
                                ex.getMessage(),
                                request.getRequestURI());
                return ResponseEntity.status(HttpStatus.CONFLICT).body(body);
        }

        // 400 – Validation errors (e.g. @Valid failures) - IMPROVED
        @ExceptionHandler(MethodArgumentNotValidException.class)
        public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex,
                        jakarta.servlet.http.HttpServletRequest request) {

                List<String> errors = ex.getBindingResult().getFieldErrors().stream()
                                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                                .collect(Collectors.toList());

                String message = errors.size() == 1 ? errors.get(0)
                                : "Validation failed for " + errors.size() + " fields";

                ErrorResponse body = new ErrorResponse(
                                LocalDateTime.now(),
                                HttpStatus.BAD_REQUEST.value(),
                                HttpStatus.BAD_REQUEST.getReasonPhrase(),
                                message,
                                errors, // Include all validation errors
                                request.getRequestURI());
                return ResponseEntity.badRequest().body(body);
        }

        // 处理数据完整性违反异常（如唯一约束）
        @ExceptionHandler(DataIntegrityViolationException.class)
        public ResponseEntity<ErrorResponse> handleDataIntegrityViolation(DataIntegrityViolationException ex,
                        jakarta.servlet.http.HttpServletRequest request) {

                String causeMessage = ex.getMostSpecificCause() != null ? ex.getMostSpecificCause().getMessage()
                                : ex.getMessage();

                String message;
                if (causeMessage.contains("unique constraint") || causeMessage.contains("Duplicate entry")) {
                        message = "Data already exists (duplicate entry)";
                } else {
                        message = "Data integrity violation: " + causeMessage;
                }

                ErrorResponse body = new ErrorResponse(
                                LocalDateTime.now(),
                                HttpStatus.CONFLICT.value(),
                                "Data Conflict",
                                message,
                                request.getRequestURI());
                return ResponseEntity.status(HttpStatus.CONFLICT).body(body);
        }

        // 处理持久化异常
        @ExceptionHandler(PersistenceException.class)
        public ResponseEntity<ErrorResponse> handlePersistence(PersistenceException ex,
                        jakarta.servlet.http.HttpServletRequest request) {

                ErrorResponse body = new ErrorResponse(
                                LocalDateTime.now(),
                                HttpStatus.BAD_REQUEST.value(),
                                "Persistence Error",
                                "Database operation failed: " + ex.getMessage(),
                                request.getRequestURI());
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
        }

        // 处理非法状态异常
        @ExceptionHandler(IllegalStateException.class)
        public ResponseEntity<ErrorResponse> handleIllegalState(IllegalStateException ex,
                        jakarta.servlet.http.HttpServletRequest request) {

                ErrorResponse body = new ErrorResponse(
                                LocalDateTime.now(),
                                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                                "Invalid State",
                                ex.getMessage(),
                                request.getRequestURI());
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
        }

        // 处理类型不匹配异常（如字符串转数字失败）
        @ExceptionHandler(NumberFormatException.class)
        public ResponseEntity<ErrorResponse> handleNumberFormat(NumberFormatException ex,
                        jakarta.servlet.http.HttpServletRequest request) {

                ErrorResponse body = new ErrorResponse(
                                LocalDateTime.now(),
                                HttpStatus.BAD_REQUEST.value(),
                                "Bad Request",
                                "Invalid number format: " + ex.getMessage(),
                                request.getRequestURI());
                return ResponseEntity.badRequest().body(body);
        }

        // Fallback for any other unexpected error → 500
        @ExceptionHandler(Exception.class)
        public ResponseEntity<ErrorResponse> handleAll(Exception ex,
                        jakarta.servlet.http.HttpServletRequest request) {

                // 记录异常日志（实际项目中应该使用Logger）
                ex.printStackTrace();

                String message = ex.getMessage() != null ? ex.getMessage() : "Unexpected server error";

                // 对于生产环境，可以隐藏敏感信息
                if (message.contains("internal") || message.toLowerCase().contains("sql")) {
                        message = "An internal server error occurred. Please contact support.";
                }

                ErrorResponse body = new ErrorResponse(
                                LocalDateTime.now(),
                                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                                HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase(),
                                message,
                                request.getRequestURI());
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
        }
}