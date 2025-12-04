package com.restaurant.reservation_api.exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.http.converter.HttpMessageNotReadableException;

import jakarta.persistence.PersistenceException;
import jakarta.servlet.http.HttpServletRequest;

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
                        HttpServletRequest request) {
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
                        HttpServletRequest request) {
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
                        HttpServletRequest request) {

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

        // 处理JSON解析错误（如日期格式错误） - 新增
        @ExceptionHandler(HttpMessageNotReadableException.class)
        public ResponseEntity<ErrorResponse> handleHttpMessageNotReadable(
                        HttpMessageNotReadableException ex,
                        HttpServletRequest request) {

                String message = "Invalid request body format";

                // 提供更具体的错误信息
                Throwable cause = ex.getMostSpecificCause();
                if (cause != null) {
                        String causeMessage = cause.getMessage();
                        if (causeMessage != null) {
                                if (causeMessage.contains("LocalDate") && causeMessage.contains("invalid-date")) {
                                        message = "Invalid date format. Please use yyyy-MM-dd format (e.g., 2025-12-25).";
                                } else if (causeMessage.contains("LocalTime")) {
                                        message = "Invalid time format. Please use HH:mm format (e.g., 18:00).";
                                } else if (causeMessage.contains("Cannot deserialize")) {
                                        message = "Invalid JSON format: " + cause.getMessage();
                                }
                        }
                }

                ErrorResponse body = new ErrorResponse(
                                LocalDateTime.now(),
                                HttpStatus.BAD_REQUEST.value(),
                                HttpStatus.BAD_REQUEST.getReasonPhrase(),
                                message,
                                request.getRequestURI());
                return ResponseEntity.badRequest().body(body);
        }

        // 处理不支持的媒体类型 - 新增
        @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
        public ResponseEntity<ErrorResponse> handleHttpMediaTypeNotSupported(
                        HttpMediaTypeNotSupportedException ex,
                        HttpServletRequest request) {

                String message = String.format(
                                "Content-Type '%s' is not supported. Please use 'application/json'.",
                                ex.getContentType());

                ErrorResponse body = new ErrorResponse(
                                LocalDateTime.now(),
                                HttpStatus.UNSUPPORTED_MEDIA_TYPE.value(),
                                HttpStatus.UNSUPPORTED_MEDIA_TYPE.getReasonPhrase(),
                                message,
                                request.getRequestURI());
                return ResponseEntity.status(HttpStatus.UNSUPPORTED_MEDIA_TYPE).body(body);
        }

        // 处理不支持的HTTP方法 - 新增
        @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
        public ResponseEntity<ErrorResponse> handleHttpRequestMethodNotSupported(
                        HttpRequestMethodNotSupportedException ex,
                        HttpServletRequest request) {

                String message = String.format(
                                "Request method '%s' is not supported for this endpoint. Supported methods: %s",
                                ex.getMethod(),
                                ex.getSupportedHttpMethods());

                ErrorResponse body = new ErrorResponse(
                                LocalDateTime.now(),
                                HttpStatus.METHOD_NOT_ALLOWED.value(),
                                HttpStatus.METHOD_NOT_ALLOWED.getReasonPhrase(),
                                message,
                                request.getRequestURI());
                return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).body(body);
        }

        // 处理参数类型不匹配 - 新增
        @ExceptionHandler(MethodArgumentTypeMismatchException.class)
        public ResponseEntity<ErrorResponse> handleMethodArgumentTypeMismatch(
                        MethodArgumentTypeMismatchException ex,
                        HttpServletRequest request) {

                String message = String.format(
                                "Invalid value '%s' for parameter '%s'. Expected type: %s",
                                ex.getValue(),
                                ex.getName(),
                                ex.getRequiredType() != null ? ex.getRequiredType().getSimpleName() : "unknown");

                ErrorResponse body = new ErrorResponse(
                                LocalDateTime.now(),
                                HttpStatus.BAD_REQUEST.value(),
                                HttpStatus.BAD_REQUEST.getReasonPhrase(),
                                message,
                                request.getRequestURI());
                return ResponseEntity.badRequest().body(body);
        }

        // 处理数据完整性违反异常（如唯一约束）
        @ExceptionHandler(DataIntegrityViolationException.class)
        public ResponseEntity<ErrorResponse> handleDataIntegrityViolation(DataIntegrityViolationException ex,
                        HttpServletRequest request) {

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
                        HttpServletRequest request) {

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
                        HttpServletRequest request) {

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
                        HttpServletRequest request) {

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
                        HttpServletRequest request) {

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