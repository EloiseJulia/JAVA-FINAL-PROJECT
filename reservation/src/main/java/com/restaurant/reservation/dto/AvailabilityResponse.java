package com.restaurant.reservation.dto;

import java.time.LocalTime;
import java.util.List;

public class AvailabilityResponse {

    // 餐厅名称
    private String restaurantName;
    // 查询的日期
    private java.time.LocalDate date;
    // 可用的时间段列表 (现在它引用的是一个独立的 public 类)
    private List<TimeSlotAvailability> availableSlots;

    public AvailabilityResponse() {
    }

    public String getRestaurantName() {
        return restaurantName;
    }

    public void setRestaurantName(String restaurantName) {
        this.restaurantName = restaurantName;
    }

    public java.time.LocalDate getDate() {
        return date;
    }

    public void setDate(java.time.LocalDate date) {
        this.date = date;
    }

    public List<TimeSlotAvailability> getAvailableSlots() {
        return availableSlots;
    }

    public void setAvailableSlots(List<TimeSlotAvailability> availableSlots) {
        this.availableSlots = availableSlots;
    }
}
