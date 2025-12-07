// src/main/java/com/example/reservation_api/controller/GlobalExceptionHandler.java

package com.example.reservation_api.controller;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import com.example.reservation_api.exception.ResourceNotFoundException; // <<< 新增导入

@ControllerAdvice // 标记这是一个用于所有 Controller 的异常处理类
public class GlobalExceptionHandler {

    // 1. 处理 ResourceNotFoundException (资源未找到) -> 404 NOT FOUND
    //    我们将使用自定义异常代替通用的 NoSuchElementException
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Object> handleResourceNotFoundException(ResourceNotFoundException ex) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", new java.util.Date());
        body.put("status", HttpStatus.NOT_FOUND.value());
        body.put("error", "Not Found");
        body.put("message", ex.getMessage());
        return new ResponseEntity<>(body, HttpStatus.NOT_FOUND);
    }

    // 2. 处理 IllegalStateException (业务冲突，例如桌子被占用) -> 409 CONFLICT
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Object> handleIllegalStateException(IllegalStateException ex) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", new java.util.Date());
        body.put("status", HttpStatus.CONFLICT.value());
        body.put("error", "Conflict");
        body.put("message", ex.getMessage());
        return new ResponseEntity<>(body, HttpStatus.CONFLICT);
    }
    
    // 3. 处理 MethodArgumentNotValidException (@Valid 校验失败) -> 400 BAD REQUEST
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Object> handleValidationExceptions(MethodArgumentNotValidException ex) {
        
        // 收集所有验证失败的字段和对应的错误消息
        Map<String, String> errors = ex.getBindingResult().getFieldErrors().stream()
                .collect(Collectors.toMap(
                        error -> error.getField(), // 字段名
                        error -> error.getDefaultMessage() // 错误信息
                ));

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", new java.util.Date());
        body.put("status", HttpStatus.BAD_REQUEST.value());
        body.put("error", "Bad Request");
        body.put("message", "Validation failed for request body.");
        body.put("validationErrors", errors); // 包含所有详细错误
        
        return new ResponseEntity<>(body, HttpStatus.BAD_REQUEST);
    }
    
}