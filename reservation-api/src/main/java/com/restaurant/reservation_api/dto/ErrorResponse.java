package com.restaurant.reservation_api.dto;

import java.time.LocalDateTime;
import java.util.Map;

// 这是一个普通的 Class，用来定义返回给前端的错误格式
public class ErrorResponse {
    private String error;
    private String message;
    private LocalDateTime timestamp;
    private Map<String, String> details; // 用于存放验证错误的细节

    // 构造函数 1：用于普通业务错误
    public ErrorResponse(String error, String message, LocalDateTime timestamp) {
        this.error = error;
        this.message = message;
        this.timestamp = timestamp;
    }

    // 构造函数 2：用于验证错误 (包含 details)
    public ErrorResponse(String error, Map<String, String> details, LocalDateTime timestamp) {
        this.error = error;
        this.details = details;
        this.timestamp = timestamp;
    }

    // Getters
    public String getError() {
        return error;
    }

    public String getMessage() {
        return message;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public Map<String, String> getDetails() {
        return details;
    }
}