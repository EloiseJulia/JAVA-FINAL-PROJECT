package com.restaurant.reservation.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND) // 映射到 HTTP 404 状态码
public class ResourceNotFoundException extends RuntimeException {

    // 序列化 ID，避免警告
    private static final long serialVersionUID = 1L;

    public ResourceNotFoundException(String resourceName, Long resourceId) {
        super(String.format("%s not found with id: %d", resourceName, resourceId));
    }

    // 只需要接受一个字符串参数，与 RestaurantService 中的调用保持一致
    public ResourceNotFoundException(String message) {
        super(message);
    }
}