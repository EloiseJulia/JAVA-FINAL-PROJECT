package com.restaurant.model.dto.response;

import java.util.List;

public class AvailabilityResponse {
    private List<Long> availableTableIds;
    private String message;

    public AvailabilityResponse(List<Long> availableTableIds, String message) {
        this.availableTableIds = availableTableIds;
        this.message = message;
    }

    public List<Long> getAvailableTableIds() { return availableTableIds; }
    public String getMessage() { return message; }
}