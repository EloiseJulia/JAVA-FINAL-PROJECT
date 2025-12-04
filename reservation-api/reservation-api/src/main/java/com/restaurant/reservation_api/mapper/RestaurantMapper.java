package com.restaurant.reservation_api.mapper;

import com.restaurant.reservation_api.dto.response.DiningTableResponse;
import com.restaurant.reservation_api.dto.response.RestaurantResponse;
import com.restaurant.reservation_api.dto.response.RestaurantSummaryResponse;
import com.restaurant.reservation_api.model.DiningTable;
import com.restaurant.reservation_api.model.Restaurant;

import java.util.List;
import java.util.stream.Collectors;

public final class RestaurantMapper {

    private RestaurantMapper() {
    }

    public static RestaurantResponse toRestaurantResponse(Restaurant restaurant) {
        List<DiningTableResponse> tables = restaurant.getTables()
                .stream()
                .map(RestaurantMapper::toDiningTableResponse)
                .collect(Collectors.toList());
        return new RestaurantResponse(
                restaurant.getId(),
                restaurant.getName(),
                restaurant.getAddress(),
                restaurant.getPhone(),
                restaurant.getOpeningTime(),
                restaurant.getClosingTime(),
                tables);
    }

    public static RestaurantSummaryResponse toRestaurantSummary(Restaurant restaurant) {
        return new RestaurantSummaryResponse(
                restaurant.getId(),
                restaurant.getName(),
                restaurant.getAddress(),
                restaurant.getPhone());
    }

    public static DiningTableResponse toDiningTableResponse(DiningTable diningTable) {
        return new DiningTableResponse(
                diningTable.getId(),
                diningTable.getName(),
                diningTable.getCapacity());
    }
}
