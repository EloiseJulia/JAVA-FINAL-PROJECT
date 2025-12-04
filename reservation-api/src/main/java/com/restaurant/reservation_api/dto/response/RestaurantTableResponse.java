package com.restaurant.reservation_api.dto.response;

import lombok.Data;

@Data
public class RestaurantTableResponse {
    private Long id;
    private Integer tableNumber;
    private Integer capacity;
    private boolean available;
}