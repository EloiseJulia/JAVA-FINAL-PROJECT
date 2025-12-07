package com.example.reservation_api.exception;

// 继承 RuntimeException，以便 Spring 可以自动回滚事务
public class ResourceNotFoundException extends RuntimeException {

    // 自动生成的构造函数
    public ResourceNotFoundException(String message) {
        super(message);
    }

    public ResourceNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}