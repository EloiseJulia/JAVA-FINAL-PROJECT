package com.restaurant.reservation_api.dto.response;

import lombok.Data;

import java.time.LocalTime;
import java.util.List;

@Data
public class RestaurantResponse {
    private Long id;
    private String name;
    private String address;
    private String phone;
    private LocalTime openingTime;
    private LocalTime closingTime;
    private List<RestaurantTableResponse> tables;
}