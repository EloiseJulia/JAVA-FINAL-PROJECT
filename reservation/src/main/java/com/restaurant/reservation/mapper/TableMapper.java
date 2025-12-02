package com.restaurant.reservation.mapper;

import com.restaurant.reservation.dto.request.CreateTableRequest;
import com.restaurant.reservation.dto.response.AvailabilitySlotResponse;
import com.restaurant.reservation.dto.response.TableResponse;
import com.restaurant.reservation.model.Restaurant;
import com.restaurant.reservation.model.RestaurantTable;

public final class TableMapper {

    private TableMapper() {
    }

    public static TableResponse toResponse(RestaurantTable table) {
        return new TableResponse(
            table.getId(),
            table.getTableNumber(),
            table.getCapacity(),
            table.getRestaurant() != null ? table.getRestaurant().getId() : null
        );
    }

    public static AvailabilitySlotResponse toAvailability(RestaurantTable table, boolean available) {
        return new AvailabilitySlotResponse(
            table.getId(),
            table.getTableNumber(),
            table.getCapacity(),
            available
        );
    }

    public static RestaurantTable fromRequest(CreateTableRequest request, Restaurant restaurant) {
        RestaurantTable table = new RestaurantTable();
        table.setTableNumber(request.getTableNumber());
        table.setCapacity(request.getCapacity());
        table.setRestaurant(restaurant);
        return table;
    }
}
