package com.restaurant.mapper;

import com.restaurant.dto.table.TableRequestDTO;
import com.restaurant.dto.table.TableResponseDTO;
import com.restaurant.model.TableEntity;
import com.restaurant.model.Restaurant;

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

        if (table.getRestaurant() != null) {
            dto.setRestaurantId(table.getRestaurant().getId());
        }

        return dto;
    }

    /**
     * Convert TableRequestDTO → TableEntity
     */
    public static TableEntity toEntity(TableRequestDTO dto, Restaurant restaurant) {
        if (dto == null)
            return null;

        TableEntity table = new TableEntity();
        table.setTableNumber(dto.getTableNumber());
        table.setCapacity(dto.getCapacity());
        table.setRestaurant(restaurant);

        return table;
    }
}
