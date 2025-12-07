package com.restaurant.restaurant_api.mapper;

import com.restaurant.restaurant_api.dto.request.table.CreateTableRequest;
import com.restaurant.restaurant_api.dto.request.table.UpdateTableRequest;
import com.restaurant.restaurant_api.dto.response.table.TableResponse;
import com.restaurant.restaurant_api.dto.response.table.TableSummaryResponse;
import com.restaurant.restaurant_api.model.entity.RestaurantTable;
import org.springframework.stereotype.Component;

@Component
public class TableMapper {

    /**
     * Convert CreateTableRequest to RestaurantTable entity
     * Note: restaurant needs to be set separately in Service
     */
    public RestaurantTable toEntity(CreateTableRequest request) {
        if (request == null) {
            return null;
        }

        RestaurantTable table = new RestaurantTable();
        table.setTableNumber(request.getTableNumber());
        table.setCapacity(request.getCapacity());
        table.setLocation(request.getLocation());
        table.setDescription(request.getDescription());
        return table;
    }

    /**
     * Convert RestaurantTable entity to TableResponse
     */
    public TableResponse toResponse(RestaurantTable table) {
        if (table == null) {
            return null;
        }

        Long restaurantId = null;
        String restaurantName = null;

        if (table.getRestaurant() != null) {
            restaurantId = table.getRestaurant().getId();
            restaurantName = table.getRestaurant().getName();
        }

        return TableResponse.builder()
                .id(table.getId())
                .tableNumber(table.getTableNumber())
                .capacity(table.getCapacity())
                .location(table.getLocation())
                .description(table.getDescription())
                .restaurantId(restaurantId)
                .restaurantName(restaurantName)
                .build();
    }

    /**
     * Convert RestaurantTable entity to TableSummaryResponse
     */
    public TableSummaryResponse toSummaryResponse(RestaurantTable table) {
        if (table == null) {
            return null;
        }

        Long restaurantId = null;
        String restaurantName = null;

        if (table.getRestaurant() != null) {
            restaurantId = table.getRestaurant().getId();
            restaurantName = table.getRestaurant().getName();
        }

        return TableSummaryResponse.builder()
                .id(table.getId())
                .tableNumber(table.getTableNumber())
                .capacity(table.getCapacity())
                .location(table.getLocation())
                .restaurantId(restaurantId)
                .restaurantName(restaurantName)
                .build();
    }

    /**
     * Update existing RestaurantTable entity with UpdateTableRequest data
     */
    public void updateEntityFromRequest(RestaurantTable existingTable, UpdateTableRequest request) {
        if (existingTable == null || request == null) {
            return;
        }

        if (request.getTableNumber() != null) {
            existingTable.setTableNumber(request.getTableNumber());
        }
        if (request.getCapacity() != null) {
            existingTable.setCapacity(request.getCapacity());
        }
        if (request.getLocation() != null) {
            existingTable.setLocation(request.getLocation());
        }
        if (request.getDescription() != null) {
            existingTable.setDescription(request.getDescription());
        }
    }
}