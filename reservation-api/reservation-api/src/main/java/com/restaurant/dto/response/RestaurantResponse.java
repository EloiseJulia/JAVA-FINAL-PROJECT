package com.restaurant.dto.response;

import java.time.*;
import java.util.List;
import java.util.stream.Collectors;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.restaurant.model.restaurant.Restaurant;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class RestaurantResponse {
    private Long id;
    private String name;
    private com.restaurant.model.restaurant.Address address;
    private String phone;
    private LocalTime openingTime;
    private LocalTime closingTime;

    private List<TableResponse> tables;
    private Integer totalSeats;

    public RestaurantResponse() {
    }

    public RestaurantResponse(Restaurant restaurant) {
        this.id = restaurant.getId();
        this.name = restaurant.getName();
        this.address = restaurant.getAddress();
        this.phone = restaurant.getPhone();
        this.openingTime = restaurant.getOpeningTime();
        this.closingTime = restaurant.getClosingTime();

        // Convert tables to TableResponse objects
        if (restaurant.getRestaurantTables() != null) {
            this.tables = restaurant.getRestaurantTables().stream()
                    .map(TableResponse::new)
                    .collect(Collectors.toList());

            // Calculate total seats
            this.totalSeats = restaurant.getRestaurantTables().stream()
                    .mapToInt(com.restaurant.model.RestaurantTable::getCapacity)
                    .sum();
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public com.restaurant.model.restaurant.Address getAddress() {
        return address;
    }

    public void setAddress(com.restaurant.model.restaurant.Address address) {
        this.address = address;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public LocalTime getOpeningTime() {
        return openingTime;
    }

    public void setOpeningTime(LocalTime openingTime) {
        this.openingTime = openingTime;
    }

    public LocalTime getClosingTime() {
        return closingTime;
    }

    public void setClosingTime(LocalTime closingTime) {
        this.closingTime = closingTime;
    }

    public List<TableResponse> getTables() {
        return tables;
    }

    public void setTables(List<TableResponse> tables) {
        this.tables = tables;
    }

    public Integer getTotalSeats() {
        return totalSeats;
    }

    public void setTotalSeats(Integer totalSeats) {
        this.totalSeats = totalSeats;
    }
}