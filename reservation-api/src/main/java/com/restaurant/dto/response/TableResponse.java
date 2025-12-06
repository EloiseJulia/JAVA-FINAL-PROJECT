package com.restaurant.dto.response;

import com.restaurant.model.RestaurantTable;

public class TableResponse {

    private Long id;
    private Integer tableNumber;
    private Integer capacity;

    public TableResponse() {
    }

    public TableResponse(Long id, Integer tableNumber, Integer capacity) {
        this.id = id;
        this.tableNumber = tableNumber;
        this.capacity = capacity;
    }

    public static TableResponse fromEntity(RestaurantTable table) {
        return new TableResponse(
                table.getId(),
                table.getTableNumber(),
                table.getCapacity()
        );
    }

    public Long getId() {
        return id;
    }

    public Integer getTableNumber() {
        return tableNumber;
    }

    public Integer getCapacity() {
        return capacity;
    }
}
