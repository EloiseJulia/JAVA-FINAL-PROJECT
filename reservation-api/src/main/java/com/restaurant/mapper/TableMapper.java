package com.restaurant.mapper;

import com.restaurant.dto.table.TableResponseDTO;
import com.restaurant.model.TableEntity;

/**
 * Mapper for TableEntity and DTOs.
 */
public class TableMapper {
    /** Convert TableEntity → TableResponseDTO */
    public static TableResponseDTO toDTO(TableEntity table) {
        if (table == null)
            return null;
        TableResponseDTO dto = new TableResponseDTO();
        dto.setId(table.getId());
        dto.setTableNumber(table.getTableNumber());
        dto.setCapacity(table.getCapacity());
        dto.setRestaurantId(table.getRestaurant().getId());
        return dto;
    }
}
