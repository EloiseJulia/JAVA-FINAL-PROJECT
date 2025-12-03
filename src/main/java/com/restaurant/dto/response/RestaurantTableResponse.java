package com.restaurant.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RestaurantTableResponse {
    private Long id;
    private String tableNumber;
    private int capacity;
    private boolean isActive;
}