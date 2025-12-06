package com.restaurant.dto.response;

import java.time.LocalTime;
import java.util.List;

public class RestaurantResponse {
    public Long id;
    public String name;
    public String address;
    public String phone;
    public LocalTime openTime;
    public LocalTime closeTime;
    public List<RestaurantTableResponse> tables;

    public RestaurantResponse(Long id, String name, String address, String phone, LocalTime openTime, LocalTime closeTime, List<RestaurantTableResponse> tables) {
        this.id = id;
        this.name = name;
        this.address = address;
        this.phone = phone;
        this.openTime = openTime;
        this.closeTime = closeTime;
        this.tables = tables;
    }
}

