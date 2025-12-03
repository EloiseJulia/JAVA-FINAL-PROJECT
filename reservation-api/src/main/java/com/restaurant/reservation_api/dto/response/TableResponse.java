package com.restaurant.reservation_api.dto.response;

/**
 * DTO for table response
 */
public class TableResponse {

    private Long id;
    private Integer tableNumber;
    private Integer capacity;
    private Long restaurantId;

    // Constructors
    public TableResponse() {
    }

    public TableResponse(Long id, Integer tableNumber, Integer capacity, Long restaurantId) {
        this.id = id;
        this.tableNumber = tableNumber;
        this.capacity = capacity;
        this.restaurantId = restaurantId;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getTableNumber() {
        return tableNumber;
    }

    public void setTableNumber(Integer tableNumber) {
        this.tableNumber = tableNumber;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }

    public Long getRestaurantId() {
        return restaurantId;
    }

    public void setRestaurantId(Long restaurantId) {
        this.restaurantId = restaurantId;
    }
}
