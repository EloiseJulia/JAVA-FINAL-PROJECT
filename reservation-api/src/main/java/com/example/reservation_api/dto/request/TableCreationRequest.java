package com.example.reservation_api.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class TableCreationRequest {

    @Min(value = 1, message = "Table number must be positive")
    @NotNull
    private Integer tableNumber; 

    @Min(value = 1, message = "Table capacity must be at least 1")
    @NotNull
    private Integer capacity; 
}