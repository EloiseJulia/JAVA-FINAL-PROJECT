package com.restaurant.reservationapi.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Max;

import static com.restaurant.reservationapi.config.AppConstraints.*;

public class CreateDiningTableRequest {

    @NotNull(message = "Table number cannot be null")
    @Min(value = MIN_TABLE_NUMBER, message = "Table number must be greater than 0")
    @Max(value = MAX_TABLE_NUMBER, message = "Table number cannot exceed " + MAX_TABLE_NUMBER)
    private Integer tableNumber;

    @NotNull(message = "Table capacity cannot be null")
    @Min(value = MIN_TABLE_CAPACITY, message = "Table capacity must be at least " + MIN_TABLE_CAPACITY)
    @Max(value = MAX_TABLE_CAPACITY, message = "Table capacity cannot exceed " + MAX_TABLE_CAPACITY)
    private Integer capacity;

    @NotNull(message = "Restaurant ID cannot be null")
    private Long restaurantId;

    public Integer getTableNumber() { return tableNumber; }
    public void setTableNumber(Integer tableNumber) { this.tableNumber = tableNumber; }

    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }

    public Long getRestaurantId() { return restaurantId; }
    public void setRestaurantId(Long restaurantId) { this.restaurantId = restaurantId; }
}
