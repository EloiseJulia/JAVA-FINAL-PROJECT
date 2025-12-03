package com.restaurant.reservation_api.dto.response;

import lombok.Data;

@Data
public class ErrorResponse {
    
    private String message;
    private String error;
    private int status;
    
    public ErrorResponse(String message, String error, int status) {
        this.message = message;
        this.error = error;
        this.status = status;
    }
}

