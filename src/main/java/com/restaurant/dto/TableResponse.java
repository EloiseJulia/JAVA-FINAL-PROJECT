package com.restaurant.dto;

import lombok.Data;

@Data
public class TableResponse {
    private Long id;
    private String tableNumber;
    private int capacity;
    private String restaurantName;
}