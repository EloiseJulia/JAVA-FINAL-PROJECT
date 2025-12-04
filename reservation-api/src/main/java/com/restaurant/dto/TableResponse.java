package com.restaurant.dto;

import com.restaurant.model.RestaurantTable;

/**
 * DTO for table responses.
 * Includes restaurant information without exposing internal relationships.
 */
public class TableResponse {

    private Long id;
    private String tableNumber;
    private Integer capacity;
    private Long restaurantId;
    private String restaurantName;

    public TableResponse() {
    }

    public TableResponse(Long id, String tableNumber, Integer capacity,
                         Long restaurantId, String restaurantName) {
        this.id = id;
        this.tableNumber = tableNumber;
        this.capacity = capacity;
        this.restaurantId = restaurantId;
        this.restaurantName = restaurantName;
    }

    /**
     * Creates a TableResponse from a RestaurantTable entity.
     *
     * @param table the restaurant table entity
     * @return the table response DTO
     */
    public static TableResponse fromEntity(RestaurantTable table) {
        return new TableResponse(
                table.getId(),
                table.getTableNumber(),
                table.getCapacity(),
                table.getRestaurant() != null ? table.getRestaurant().getId() : null,
                table.getRestaurant() != null ? table.getRestaurant().getName() : null
        );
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

    public Long getRestaurantId() {
        return restaurantId;
    }

    public void setRestaurantId(Long restaurantId) {
        this.restaurantId = restaurantId;
    }

    public String getRestaurantName() {
        return restaurantName;
    }

    public void setRestaurantName(String restaurantName) {
        this.restaurantName = restaurantName;
    }
}

