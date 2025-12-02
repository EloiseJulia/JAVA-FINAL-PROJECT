package com.restaurant.model.dto.response;

import lombok.Data;

@Data
public class TableResponse {
    private Long id;
    private String tableNumber;
    private Integer capacity;
    private Long restaurantId;

    public static TableResponse from(com.restaurant.model.entity.RestaurantTable table) {
        TableResponse response = new TableResponse();
        response.setId(table.getId());
        response.setTableNumber(table.getTableNumber());
        response.setCapacity(table.getCapacity());
        response.setRestaurantId(table.getRestaurant().getId());
        return response;
    }
}
