package com.restaurant.dto.response;

import java.time.LocalTime;
import java.util.List;

public class RestaurantResponse {
    private Long id;
    private String name;
    private String address;
    private LocalTime openingTime;
    private LocalTime closingTime;
    private List<TableResponse> tables;

    // Constructors/Getters/Setters (similar)
    public RestaurantResponse() {}

    public RestaurantResponse(Long id, String name, String address, LocalTime openingTime, LocalTime closingTime, List<TableResponse> tables) {
        this.id = id;
        this.name = name;
        this.address = address;
        this.openingTime = openingTime;
        this.closingTime = closingTime;
        this.tables = tables;
    }

    // Getters/Setters omitted, add as needed
}