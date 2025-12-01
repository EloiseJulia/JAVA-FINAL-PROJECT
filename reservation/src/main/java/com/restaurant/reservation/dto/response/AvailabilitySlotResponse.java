package com.restaurant.reservation.dto.response;

public class AvailabilitySlotResponse {
    private Long tableId;
    private String tableNumber;
    private int capacity;
    private boolean available;

    public AvailabilitySlotResponse(Long tableId, String tableNumber, int capacity, boolean available) {
        this.tableId = tableId;
        this.tableNumber = tableNumber;
        this.capacity = capacity;
        this.available = available;
    }

    public Long getTableId() {
        return tableId;
    }

    public String getTableNumber() {
        return tableNumber;
    }

    public int getCapacity() {
        return capacity;
    }

    public boolean isAvailable() {
        return available;
    }
}
