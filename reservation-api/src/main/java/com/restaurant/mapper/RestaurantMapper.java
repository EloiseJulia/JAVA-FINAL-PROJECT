package com.restaurant.mapper;

import com.restaurant.dto.restaurant.RestaurantRequestDTO;
import com.restaurant.dto.restaurant.RestaurantResponseDTO;
import com.restaurant.model.Restaurant;

/**
 * Mapper for Restaurant entity and DTOs (using RequestDTO / ResponseDTO
 * naming).
 */
public class RestaurantMapper {
    /** Convert RestaurantRequestDTO → Restaurant entity */
    public static Restaurant toEntity(RestaurantRequestDTO dto) {
        if (dto == null)
            return null;
        Restaurant r = new Restaurant();
        r.setName(dto.getName());
        r.setAddress(dto.getAddress());
        r.setPhone(dto.getPhone());
        r.setOpeningTime(dto.getOpeningTime());
        r.setClosingTime(dto.getClosingTime());
        return r;
    }

    /** Convert Restaurant → RestaurantResponseDTO */
    public static RestaurantResponseDTO toDTO(Restaurant restaurant) {
        if (restaurant == null)
            return null;
        RestaurantResponseDTO dto = new RestaurantResponseDTO();
        dto.setId(restaurant.getId());
        dto.setName(restaurant.getName());
        dto.setAddress(restaurant.getAddress());
        dto.setPhone(restaurant.getPhone());
        dto.setOpeningTime(restaurant.getOpeningTime());
        dto.setClosingTime(restaurant.getClosingTime());
        return dto;
    }
}
