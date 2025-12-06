package com.restaurant.service;

import com.restaurant.dto.response.RestaurantResponse;
import com.restaurant.dto.response.RestaurantResponse.TableResponse;

import java.time.LocalDate;
import java.util.List;

public interface RestaurantService {
    
    List<RestaurantResponse> getAllRestaurants();
    
    RestaurantResponse getRestaurantById(Long id);
    
    List<TableResponse> getRestaurantTables(Long restaurantId);
    
    List<String> checkAvailability(Long restaurantId, LocalDate date);
}

