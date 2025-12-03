// 路径应为: 
// src/main/java/com/restaurant/reservation/exception/ResourceConflictException.java

package com.restaurant.reservation.exception;

// 继承自 RuntimeException，以确保 Spring 可以将其作为运行时异常处理
public class ResourceConflictException extends RuntimeException {

    public ResourceConflictException(String message) {
        super(message);
    }
}