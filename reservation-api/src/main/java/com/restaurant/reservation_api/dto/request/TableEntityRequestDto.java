package com.restaurant.reservation_api.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
// import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class TableEntityRequestDto {
    @NotNull(message = "Restaurant ID is required")
    private Long restaurantId;

    @NotNull(message = "Capacity is required")
    @Min(value = 1, message = "Capacity must be at least 1")
    private Integer capacity;

    @NotNull(message = "Table number is required") // 改为 String + 非空校验
    private Integer tableNumber; // ← 关键修改：Integer → String
}