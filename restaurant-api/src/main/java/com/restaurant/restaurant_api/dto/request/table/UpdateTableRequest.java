package com.restaurant.restaurant_api.dto.request.table;

import jakarta.validation.constraints.NotNull;

public class UpdateTableRequest {

    @NotNull(message = "Table ID cannot be null")
    private Long id;

    @NotNull(message = "Table capacity cannot be null")
    private Integer capacity;

    @NotNull(message = "Table number cannot be null")
    private String tableNumber;

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }

    public String getTableNumber() {
        return tableNumber;
    }

    public void setTableNumber(String tableNumber) {
        this.tableNumber = tableNumber;
    }
}
