package com.restaurant.reservation_api.dto.response;

import java.time.LocalDate;
import java.util.List;

public class AvailabilityResponse {
    private Long restaurantId;
    private String restaurantName;
    private LocalDate date;
    private List<TableAvailabilityResponse> tables;

    public AvailabilityResponse() {

    }

    public AvailabilityResponse(Long restaurantId, String restaurantName, LocalDate date,
            List<TableAvailabilityResponse> tables) {
        this.restaurantId = restaurantId;
        this.restaurantName = restaurantName;
        this.date = date;
        this.tables = tables;
    }

    public Long getRestaurantId() {
        return restaurantId;
    }

    public String getRestaurantName() {
        return restaurantName;
    }

    public void setRestaurantName(String restaurantName) {
        this.restaurantName = restaurantName;
    }

    public void setRestaurantId(Long restaurantId) {
        this.restaurantId = restaurantId;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public List<TableAvailabilityResponse> getTables() {
        return tables;
    }

    public void setTables(List<TableAvailabilityResponse> tables) {
        this.tables = tables;
    }

}
