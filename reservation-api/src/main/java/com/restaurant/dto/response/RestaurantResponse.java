package com.restaurant.dto.response;

import java.time.LocalTime;
import java.util.List;

public class RestaurantResponse {

    private Long id;
    private String name;
    private String address;
    private String phone;
    private LocalTime openingTime;
    private LocalTime closingTime;
    private List<TableResponse> tables;

    public RestaurantResponse() {
    }

    public RestaurantResponse(Long id, String name, String address, String phone,
                             LocalTime openingTime, LocalTime closingTime, List<TableResponse> tables) {
        this.id = id;
        this.name = name;
        this.address = address;
        this.phone = phone;
        this.openingTime = openingTime;
        this.closingTime = closingTime;
        this.tables = tables;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getAddress() {
        return address;
    }

    public String getPhone() {
        return phone;
    }

    public LocalTime getOpeningTime() {
        return openingTime;
    }

    public LocalTime getClosingTime() {
        return closingTime;
    }

    public List<TableResponse> getTables() {
        return tables;
    }
}

