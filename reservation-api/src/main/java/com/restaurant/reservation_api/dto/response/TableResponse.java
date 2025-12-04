package com.restaurant.reservation_api.dto.response;

public class TableResponse {
    private Long id;
    private String name;
    private int capacity;

    public TableResponse() {
    }

    public TableResponse(Long id, String name, int capacity) {
        this.id = id;
        this.name = name;
        this.capacity = capacity;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getCapacity() {
        return capacity;
    }
}