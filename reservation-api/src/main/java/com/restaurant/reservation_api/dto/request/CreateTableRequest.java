package com.restaurant.reservation_api.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class CreateTableRequest {
    @NotNull(message = "Table number is required")
    private Integer tableNumber;

    @NotNull(message = "Table capacity is required")
    @Size(min = 1, message = "Capacity must be at least 1")
    private Integer capacity;

    public CreateTableRequest() {
    }

    public CreateTableRequest(Integer tableNumber, Integer capacity) {
        this.tableNumber = tableNumber;
        this.capacity = capacity;
    }

    // Getter and Setter
    public Integer getTableNumber() {
        return tableNumber;
    }

    public void setTableNumber(Integer tableNumber) {
        this.tableNumber = tableNumber;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }
}
