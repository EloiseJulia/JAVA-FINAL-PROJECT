package com.restaurant.reservation_api.dto.response;

import lombok.Data;

import java.time.LocalTime;
import java.util.List;

@Data
public class RestaurantResponse {
    private Long id;
    private String name;
    private String address;

    private String phoneNumber;

    private LocalTime openTime;

    private LocalTime closeTime;

    private List<RestaurantTableResponse> tables;
}