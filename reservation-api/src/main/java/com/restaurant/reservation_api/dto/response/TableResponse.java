package com.restaurant.reservation_api.dto.response;

import lombok.Data;

@Data
public class TableResponse {
    private Long id;
    private String tableNumber;
    private Integer capacity;
}