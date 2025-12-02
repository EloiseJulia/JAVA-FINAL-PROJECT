package com.restaurant.reservation_api.dto.response;

import java.util.ArrayList;
import java.util.List;

public class TableAvailabilityResponse {
    private Long tableId;
    private String tableNumber;
    private Integer capacity;
    private List<TimeSlotResponse> availableSlots;

    public TableAvailabilityResponse() {
        this.availableSlots = new ArrayList<>();
    }

    public TableAvailabilityResponse(Long tableId, String tableNumber, Integer capacity) {
        this.tableId = tableId;
        this.tableNumber = tableNumber;
        this.capacity = capacity;
        this.availableSlots = new ArrayList<>();
    }

    public Long getTableId() {
        return tableId;
    }

    public void setTableId(Long tableId) {
        this.tableId = tableId;
    }

    public String getTableNumber() {
        return tableNumber;
    }

    public void setTableNumber(String tableNumber) {
        this.tableNumber = tableNumber;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }

    public List<TimeSlotResponse> getAvailableSlots() {
        return availableSlots;
    }

    public void setAvailableSlots(List<TimeSlotResponse> availableSlots) {
        this.availableSlots = availableSlots != null ? availableSlots : new ArrayList<>();
    }

}
