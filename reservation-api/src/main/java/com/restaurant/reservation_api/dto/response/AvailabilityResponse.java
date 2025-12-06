package com.restaurant.reservation_api.dto.response;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class AvailabilityResponse {
    private Long restaurantId;
    private LocalDate date;
    private List<LocalTime> availableTimeSlots;

    public AvailabilityResponse(Long restaurantId, LocalDate date, List<LocalTime> availableTimeSlots) {
        this.restaurantId = restaurantId;
        this.date = date;
        this.availableTimeSlots = availableTimeSlots;
    }

    public Long getRestaurantId() {
        return restaurantId;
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

    public List<LocalTime> getAvailableTimeSlots() {
        return availableTimeSlots;
    }

    public void setAvailableTimeSlots(List<LocalTime> availableTimeSlots) {
        this.availableTimeSlots = availableTimeSlots;
    }
}