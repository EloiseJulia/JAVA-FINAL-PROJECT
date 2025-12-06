package com.restaurant.restaurant_api.service;

import com.restaurant.restaurant_api.model.entity.Restaurant;
import java.util.List;

public interface RestaurantService {

    Restaurant createRestaurant(Restaurant restaurant);

    Restaurant getRestaurantById(Long restaurantId);

    List<Restaurant> getAllRestaurants();

    boolean isRestaurantOpen(Long restaurantId, String dateTime);

    void updateRestaurant(Long restaurantId, Restaurant updatedRestaurant);
}
