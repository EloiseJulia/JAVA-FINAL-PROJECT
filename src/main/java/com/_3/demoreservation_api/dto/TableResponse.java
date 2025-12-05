package com._3.demoreservation_api.dto;

public class TableResponse {
    private Long id;
    private Integer tableNumber;
    private Integer capacity;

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