package com.restaurant.reservation.dto.response;

public class TableResponse {
    private Long id;
    private String tableNumber;
    private int capacity;
    private Long restaurantId;

    public TableResponse(Long id, String tableNumber, int capacity, Long restaurantId) {
        this.id = id;
        this.tableNumber = tableNumber;
        this.capacity = capacity;
        this.restaurantId = restaurantId;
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

    public Long getRestaurantId() {
        return restaurantId;
    }
}
