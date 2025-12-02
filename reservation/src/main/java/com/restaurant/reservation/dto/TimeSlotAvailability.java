package com.restaurant.reservation.dto;

import java.time.LocalTime;

// 必须是 public 才能被 ReservationService 访问
public class TimeSlotAvailability {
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