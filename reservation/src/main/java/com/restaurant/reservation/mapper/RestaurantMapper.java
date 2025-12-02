package com.restaurant.reservation.mapper;

import com.restaurant.reservation.dto.request.CreateRestaurantRequest;
import com.restaurant.reservation.dto.response.RestaurantResponse;
import com.restaurant.reservation.dto.response.TableResponse;
import com.restaurant.reservation.model.Restaurant;
import java.util.List;
import java.util.stream.Collectors;

public final class RestaurantMapper {

    private RestaurantMapper() {
    }

    public static RestaurantResponse toResponse(Restaurant restaurant) {
        List<TableResponse> tables = restaurant.getTables().stream()
            .map(TableMapper::toResponse)
            .collect(Collectors.toList());
        return new RestaurantResponse(
            restaurant.getId(),
            restaurant.getName(),
            restaurant.getAddress(),
            restaurant.getPhone(),
            restaurant.getOpenTime(),
            restaurant.getCloseTime(),
            tables
        );
    }

    public static Restaurant fromRequest(CreateRestaurantRequest request) {
        Restaurant restaurant = new Restaurant();
        restaurant.setName(request.getName());
        restaurant.setAddress(request.getAddress());
        restaurant.setPhone(request.getPhone());
        restaurant.setOpenTime(request.getOpenTime());
        restaurant.setCloseTime(request.getCloseTime());
        return restaurant;
    }
}
