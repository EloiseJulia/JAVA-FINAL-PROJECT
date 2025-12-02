package com.restaurant.reservation_api.dto.response;

import java.time.LocalTime;

public class AvailableTableResponse {
    private Long tableId;
    private String tableNumber;
    private Integer capacity;
    private LocalTime availableFrom;
    private LocalTime availableTo;

    public AvailableTableResponse() {

    }

    public AvailableTableResponse(Long tableId, String tableNumber, Integer capacity, LocalTime availableFrom,
            LocalTime availableTo) {
        this.tableId = tableId;
        this.tableNumber = tableNumber;
        this.capacity = capacity;
        this.availableFrom = availableFrom;
        this.availableTo = availableTo;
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

    public LocalTime getAvailableFrom() {
        return availableFrom;
    }

    public void setAvailableFrom(LocalTime availableFrom) {
        this.availableFrom = availableFrom;
    }

    public LocalTime getAvailableTo() {
        return availableTo;
    }

    public void setAvailableTo(LocalTime availableTo) {
        this.availableTo = availableTo;
    }

}
