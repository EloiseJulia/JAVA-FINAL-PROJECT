package com.restaurant.dto.response;

import java.util.List;

public class AvailabilitySlotResponse {

    private String startTime;
    private String endTime;
    private List<Long> availableTableIds;

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public List<Long> getAvailableTableIds() {
        return availableTableIds;
    }

    public void setAvailableTableIds(List<Long> availableTableIds) {
        this.availableTableIds = availableTableIds;
    }
}




