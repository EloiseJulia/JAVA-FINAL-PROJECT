package com.restaurant.reservation_api.dto.response;

import java.util.List;

public class TableAvailabilityResponse {

    private Long tableId;
    private String tableName;
    private int capacity;
    private List<TimeSlotResponse> availableSlots;

    public TableAvailabilityResponse() {
    }

    public TableAvailabilityResponse(Long tableId, String tableName, int capacity,
            List<TimeSlotResponse> availableSlots) {
        this.tableId = tableId;
        this.tableName = tableName;
        this.capacity = capacity;
        this.availableSlots = availableSlots;
    }

    public Long getTableId() {
        return tableId;
    }

    public void setTableId(Long tableId) {
        this.tableId = tableId;
    }

    public String getTableName() {
        return tableName;
    }

    public void setTableName(String tableName) {
        this.tableName = tableName;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public List<TimeSlotResponse> getAvailableSlots() {
        return availableSlots;
    }

    public void setAvailableSlots(List<TimeSlotResponse> availableSlots) {
        this.availableSlots = availableSlots;
    }
}
