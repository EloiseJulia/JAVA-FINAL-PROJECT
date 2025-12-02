package com.restaurant.reservation_api.dto.request;

import jakarta.validation.constraints.NotNull;

public class UpdateReservationRequest {
    
    @NotNull(message = "Status is required")
    private String status;
    
    // Getter 和 Setter 方法
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
}