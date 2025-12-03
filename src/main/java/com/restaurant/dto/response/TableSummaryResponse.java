package com.restaurant.dto.response;

public class TableSummaryResponse {
    private Long id;
    private String tableNumber;
    private int capacity;

    // Getters
    public Long getId() {
        return id;
    }

    public String getTableNumber() {
        return tableNumber;
    }

    public int getCapacity() {
        return capacity;
    }

    // Setters
    public void setId(Long id) {
        this.id = id;
    }

    public void setTableNumber(String tableNumber) {
        this.tableNumber = tableNumber;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }
}