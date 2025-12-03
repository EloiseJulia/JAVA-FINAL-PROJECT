package com.restaurant.reservation_api.dto.response;

import lombok.Data;

@Data
public class RestaurantSummaryResponse {
    private Long id;
    private String name;
    private String address;
    private String openingHours;
}