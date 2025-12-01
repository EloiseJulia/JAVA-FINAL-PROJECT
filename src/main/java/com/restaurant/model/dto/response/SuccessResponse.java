package main.java.com.restaurant.model.dto.response;

import lombok.Data;

@Data
public class SuccessResponse<T> {
    private boolean success;
    private String message;
    private T data;
    private long timestamp;

    public SuccessResponse(String message, T data) {
        this.success = true;
        this.message = message;
        this.data = data;
        this.timestamp = System.currentTimeMillis();
    }

    public static <T> SuccessResponse<T> of(String message, T data) {
        return new SuccessResponse<>(message, data);
    }

    public static SuccessResponse<Void> of(String message) {
        return new SuccessResponse<>(message, null);
    }
}