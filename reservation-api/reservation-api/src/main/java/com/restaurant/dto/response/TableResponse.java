package com.restaurant.dto.response;

import com.restaurant.model.RestaurantTable;

public class TableResponse {
    private Long id;
    private int tableNumber;
    private int capacity;

    public TableResponse() {
    }

    public TableResponse(RestaurantTable table) {
        this.id = table.getId();
        this.tableNumber = table.getTableNumber();
        this.capacity = table.getCapacity();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public int getTableNumber() {
        return tableNumber;
    }

    public void setTableNumber(int tableNumber) {
        this.tableNumber = tableNumber;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }
}