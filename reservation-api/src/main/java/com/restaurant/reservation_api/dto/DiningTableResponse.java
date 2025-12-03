package com.restaurant.reservation_api.dto;

public class DiningTableResponse {
    private Long id;
    private Integer capacity;
    private Integer table_number;

    public DiningTableResponse() {

    }

    public DiningTableResponse(Long id, Integer capacity, Integer table_number) {
        this.id = id;
        this.capacity = capacity;
        this.table_number = table_number;
    }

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

    public Integer getTable_number() {
        return table_number;
    }

    public void setTable_number(Integer table_number) {
        this.table_number = table_number;
    }
}
