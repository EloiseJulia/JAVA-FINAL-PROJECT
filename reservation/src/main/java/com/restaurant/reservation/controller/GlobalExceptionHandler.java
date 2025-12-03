package com.restaurant.reservation.controller;

import com.restaurant.reservation.exception.ResourceConflictException; // 确保导入 409 冲突异常
import com.restaurant.reservation.exception.ResourceNotFoundException;
import com.restaurant.reservation.exception.ValidationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.HashMap;
import java.util.Map;

// 使用 @ControllerAdvice 或 @RestControllerAdvice
@ControllerAdvice
public class GlobalExceptionHandler {

    // 1. 处理 Bean Validation 失败的异常 (@NotNull, @Min, @Size 等注解)
    // 映射到 400 Bad Request
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationExceptions(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = error instanceof FieldError ? ((FieldError) error).getField() : error.getObjectName();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });
        return new ResponseEntity<>(errors, HttpStatus.BAD_REQUEST); // 400 Bad Request
    }

    // 2. 处理自定义 ValidationException
    // 通常用于 Service 层的业务规则校验 (例如：预订日期在过去、容量不足)
    // 映射到 400 Bad Request
    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<String> handleCustomValidation(ValidationException ex) {
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.BAD_REQUEST); // 400 Bad Request
    }

    // 3. 处理 ResourceNotFoundException
    // 用于资源不存在的场景 (例如：GET /reservations/999)
    // 映射到 404 Not Found
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<String> handleResourceNotFound(ResourceNotFoundException ex) {
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.NOT_FOUND); // 404 Not Found
    }

    // 4. 处理 ResourceConflictException ⭐️ 关键修正
    // 用于业务逻辑冲突的场景 (例如：双重预订、重复 Email、重复取消/无效状态转换)
    // 映射到 409 Conflict
    @ExceptionHandler(ResourceConflictException.class)
    public ResponseEntity<String> handleResourceConflict(ResourceConflictException ex) {
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.CONFLICT); // 409 Conflict
    }

    // 5. [可选] 处理 Service 中抛出的 IllegalArgumentException
    // ⚠️ 建议您在 Service 层停止使用 IllegalArgumentException，而改为抛出 ValidationException 或
    // ResourceConflictException，
    // 这样状态码更清晰。如果保留，它仍映射到 400。
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleIllegalArgumentException(IllegalArgumentException ex) {
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.BAD_REQUEST); // 400 Bad Request
    }
}