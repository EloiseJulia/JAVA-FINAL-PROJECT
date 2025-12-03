package com.restaurant.dto.response;

import com.restaurant.entity.DiningTable;

public class TableResponse {
    private final Long id;
    private final String tableNumber;
    private final int capacity;

    public TableResponse(DiningTable table) {
        this.id = table.getId();
        this.tableNumber = table.getTableNumber();
        this.capacity = table.getCapacity();
    }

    public Long getId() {
        return id;
    }

    public String getTableNumber() {
        return tableNumber;
    }

    public int getCapacity() {
        return capacity;
    }
}