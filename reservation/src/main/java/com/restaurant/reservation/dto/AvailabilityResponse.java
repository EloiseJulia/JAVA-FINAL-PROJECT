package com.restaurant.reservation.dto;

import java.time.LocalTime;
import java.util.List;

public class AvailabilityResponse {

    // 餐厅名称
    private String restaurantName;
    // 查询的日期
    private java.time.LocalDate date;
    // 可用的时间段列表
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

// 内部类或单独文件：用于表示特定时间段的可用性
class TimeSlotAvailability {
    private LocalTime time;
    private int totalTables; // 该时间段总桌数
    private int availableTables; // 该时间段可用桌数

    public TimeSlotAvailability() {
    }

    public TimeSlotAvailability(LocalTime time, int totalTables, int availableTables) {
        this.time = time;
        this.totalTables = totalTables;
        this.availableTables = availableTables;
    }

    public LocalTime getTime() {
        return time;
    }

    public void setTime(LocalTime time) {
        this.time = time;
    }

    public int getTotalTables() {
        return totalTables;
    }

    public void setTotalTables(int totalTables) {
        this.totalTables = totalTables;
    }

    public int getAvailableTables() {
        return availableTables;
    }

    public void setAvailableTables(int availableTables) {
        this.availableTables = availableTables;
    }
}