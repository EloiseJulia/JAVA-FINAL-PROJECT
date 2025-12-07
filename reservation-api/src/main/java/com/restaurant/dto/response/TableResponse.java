package com.restaurant.dto.response;

public class TableResponse {

    private Long id;
    private Integer tableNumber;
    private Integer capacity;

    public TableResponse() {
    }

    public TableResponse(Long id, Integer tableNumber, Integer capacity) {
        this.id = id;
        this.tableNumber = tableNumber;
        this.capacity = capacity;
    }

    public Long getId() {
        return id;
    }

    public Integer getTableNumber() {
        return tableNumber;
    }

    public Integer getCapacity() {
        return capacity;
    }
}

