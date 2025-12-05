package com.restaurant.reservation_api.dto.request;

import jakarta.validation.constraints.NotNull;

public class UpdateReservationRequest {
    
    @NotNull(message = "Status is required")
    private String status;
    

    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
}