package com.restaurant.dto.response;

import java.time.LocalTime;

public class TimeSlotResponse {

    private LocalTime startTime;
    private LocalTime endTime;
    private Integer availableTables;

    public TimeSlotResponse() {
    }

    public TimeSlotResponse(LocalTime startTime, LocalTime endTime, Integer availableTables) {
        this.startTime = startTime;
        this.endTime = endTime;
        this.availableTables = availableTables;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public Integer getAvailableTables() {
        return availableTables;
    }
}

