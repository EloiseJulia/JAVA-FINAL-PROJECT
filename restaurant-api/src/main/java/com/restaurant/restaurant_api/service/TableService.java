package com.restaurant.restaurant_api.service;

import com.restaurant.restaurant_api.model.entity.RestaurantTable;
import com.restaurant.restaurant_api.model.entity.Restaurant;

import java.util.List;
import java.util.Optional;

public interface TableService {

    RestaurantTable createTable(RestaurantTable restaurantTable, Restaurant restaurant);

    List<RestaurantTable> getTablesByRestaurant(Restaurant restaurant);

    Optional<RestaurantTable> getTableById(Long tableId);

    RestaurantTable updateTable(Long tableId, RestaurantTable updatedTable);

    void deleteTable(Long tableId);
}
