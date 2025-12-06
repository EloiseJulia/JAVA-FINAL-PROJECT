package com.restaurant.dto.response;

import com.restaurant.model.Restaurant;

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

    public static RestaurantResponse fromEntity(Restaurant restaurant) {
        RestaurantResponse response = new RestaurantResponse();
        response.id = restaurant.getId();
        response.name = restaurant.getName();
        response.address = restaurant.getAddress();
        response.phone = restaurant.getPhone();
        response.openingTime = restaurant.getOpeningTime();
        response.closingTime = restaurant.getClosingTime();
        response.tables = restaurant.getTables().stream()
                .map(TableResponse::fromEntity)
                .toList();
        return response;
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
