package com.restaurant.reservation_api.dto.response;

public class RestaurantTableResponse {
    private Long id;
    private String tableNumber;
    private Integer capacity;

    public RestaurantTableResponse() {
    }

    public RestaurantTableResponse(Long id, String tableNumber, Integer capacity) {
        this.id = id;
        this.tableNumber = tableNumber;
        this.capacity = capacity;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTableNumber() {
        return tableNumber;
    }

    public void setTableNumber(String tableNumber) {
        this.tableNumber = tableNumber;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }

}
