package com.restaurant.reservation_api.model.dto;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class AvailabilityResponseDTO {
    private Long restaurantId;
    private LocalDate date;
    private List<LocalTime> availableSlots;

    public AvailabilityResponseDTO(Long restaurantId, LocalDate date, List<LocalTime> availableSlots) {
        this.restaurantId = restaurantId;
        this.date = date;
        this.availableSlots = availableSlots;
    }

    // Getters and Setters
    public Long getRestaurantId() { return restaurantId; }
    public void setRestaurantId(Long restaurantId) { this.restaurantId = restaurantId; }
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    public List<LocalTime> getAvailableSlots() { return availableSlots; }
    public void setAvailableSlots(List<LocalTime> availableSlots) { this.availableSlots = availableSlots; }
}