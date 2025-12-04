package com.restaurant.reservation_api.dto.request;

public class CreateTableRequest {
    private String name;
    private int capacity;

    public CreateTableRequest() {
    }

    public CreateTableRequest(String name, int capacity) {
        this.name = name;
        this.capacity = capacity;
    }

    public String getName() {
        return name;
    }

    public int getCapacity() {
        return capacity;
    }
}
