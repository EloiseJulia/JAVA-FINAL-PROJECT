package com.restaurant.restaurant_api.service;

import com.restaurant.restaurant_api.model.entity.Restaurant;
import com.restaurant.restaurant_api.model.entity.RestaurantTable;

import java.time.LocalDateTime;
import java.util.List;

public interface AvailabilityService {

    List<RestaurantTable> getAvailableTables(Restaurant restaurant, LocalDateTime dateTime);

    boolean isRestaurantAvailable(Restaurant restaurant, LocalDateTime dateTime);
}
