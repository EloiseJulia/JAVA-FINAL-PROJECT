package com.restaurant.reservation_api.dto.response;

import lombok.Data;

@Data
public class RestaurantTableResponse {
    private Long id;
    private String tableNumber;
    private Integer capacity;
    private boolean isAvailable;
}