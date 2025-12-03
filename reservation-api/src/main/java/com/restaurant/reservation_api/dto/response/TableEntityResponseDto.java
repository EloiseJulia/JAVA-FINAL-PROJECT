package com.restaurant.reservation_api.dto.response;

import lombok.Data;

@Data
public class TableEntityResponseDto {
    private Long id;
    private Integer capacity;
    private Integer tableNumber;
    private Long restaurantId;
}