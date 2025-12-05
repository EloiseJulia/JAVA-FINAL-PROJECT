package com.restaurant.reservation_api.mapper;

import com.restaurant.reservation_api.dto.response.TableResponse;
import com.restaurant.reservation_api.entity.TableEntity;
import org.springframework.stereotype.Component;

@Component
public class TableMapper {

    public TableResponse toResponse(TableEntity table) {
        if (table == null) {
            return null;
        }

        return TableResponse.builder()
                .id(table.getId())
                .tableNumber(table.getTableNumber())
                .description(table.getDescription())
                .capacity(table.getCapacity())
                .tableType(table.getTableType())
                .isAvailable(table.getIsAvailable())
                .restaurantId(table.getRestaurant().getId())
                .restaurantName(table.getRestaurant().getName())
                .build();
    }
}
