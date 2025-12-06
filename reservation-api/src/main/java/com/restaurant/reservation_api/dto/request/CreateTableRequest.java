package com.restaurant.reservation_api.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateTableRequest {
    // Tablenumber is optional in update
    @NotBlank(message = "Tablenumber is required")
    private String tableNumber;

    @Min(value = 1, message = "capacity must > 1")
    private Integer capacity;
}
