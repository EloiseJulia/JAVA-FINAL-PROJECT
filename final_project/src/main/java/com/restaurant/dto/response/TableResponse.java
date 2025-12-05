package com.restaurant.dto.response;

public class TableResponse {
    private Long id;
    private Integer number;
    private Integer capacity;

    // Constructors/Getters/Setters
    public TableResponse() {}

    public TableResponse(Long id, Integer number, Integer capacity) {
        this.id = id;
        this.number = number;
        this.capacity = capacity;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Integer getNumber() { return number; }
    public void setNumber(Integer number) { this.number = number; }
    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }
}