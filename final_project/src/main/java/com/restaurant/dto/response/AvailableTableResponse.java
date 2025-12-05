package com.restaurant.dto.response;

public class AvailableTableResponse extends TableResponse {
    // Extends TableResponse, no extra fields needed
    public AvailableTableResponse(Long id, Integer number, Integer capacity) {
        super(id, number, capacity);
    }
}