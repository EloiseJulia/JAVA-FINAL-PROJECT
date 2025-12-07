package com.restaurant.restaurant_api.dto.response.table;

public class TableSummaryResponse {

    private Long id;
    private Integer capacity;

    // Constructor
    public TableSummaryResponse(Long id, Integer capacity) {
        this.id = id;
        this.capacity = capacity;
    }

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
}
