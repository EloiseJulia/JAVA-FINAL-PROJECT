package com.restaurant.dto.availability;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class AvailabilityCheckDTO {
    private Long restaurantId;
    private LocalDateTime time;
    private LocalDate date;
    private int guests;

    public AvailabilityCheckDTO() {
    }

    public AvailabilityCheckDTO(Long restaurantId, LocalDateTime time, LocalDate date, int guests) {
        this.restaurantId = restaurantId;
        this.time = time;
        this.date = date;
        this.guests = guests;
    }

    public Long getRestaurantId() {
        return restaurantId;
    }

    public void setRestaurantId(Long restaurantId) {
        this.restaurantId = restaurantId;
    }

    public LocalDateTime getTime() {
        return time;
    }

    public void setTime(LocalDateTime time) {
        this.time = time;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public int getGuests() {
        return guests;
    }

    public void setGuests(int guests) {
        this.guests = guests;
    }
}
