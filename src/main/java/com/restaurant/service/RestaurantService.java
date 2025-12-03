package com.restaurant.service;

import com.restaurant.dto.response.RestaurantResponse;
import java.util.List;

public interface RestaurantService {
    // Functional Requirement: Get Restaurant details (including linked tables)
    RestaurantResponse getRestaurantDetails(Long restaurantId);

    // Functional Requirement: Get all restaurants (optional, for scalability)
    List<RestaurantResponse> getAllRestaurants();
}