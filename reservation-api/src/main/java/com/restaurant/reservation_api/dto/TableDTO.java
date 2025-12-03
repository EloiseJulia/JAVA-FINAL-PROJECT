package com.restaurant.reservation_api.dto;

import lombok.Value;

@Value
public class TableDTO {
    Long id;
    int capacity;
    String tableNumber;
}