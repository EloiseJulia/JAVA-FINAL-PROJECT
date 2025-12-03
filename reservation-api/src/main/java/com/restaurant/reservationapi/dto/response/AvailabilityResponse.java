// dto/response/AvailabilityResponse.java
package com.restaurant.reservationapi.dto.response;

import java.time.LocalDateTime;
import java.util.List;

public class AvailabilityResponse {
    private Long restaurantId;
    private LocalDateTime date;
    private List<TableAvailability> availableTables;

    public AvailabilityResponse() {}

    public AvailabilityResponse(Long restaurantId, LocalDateTime date, List<TableAvailability> availableTables) {
        this.restaurantId = restaurantId;
        this.date = date;
        this.availableTables = availableTables;
    }

    // Getter和Setter
    public Long getRestaurantId() { return restaurantId; }
    public void setRestaurantId(Long restaurantId) { this.restaurantId = restaurantId; }

    public LocalDateTime getDate() { return date; }
    public void setDate(LocalDateTime date) { this.date = date; }

    public List<TableAvailability> getAvailableTables() { return availableTables; }
    public void setAvailableTables(List<TableAvailability> availableTables) {
        this.availableTables = availableTables;
    }
}