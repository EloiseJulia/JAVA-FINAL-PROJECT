package com.restaurant.service;

import com.restaurant.dto.request.CreateRestaurantRequest;
import com.restaurant.dto.request.CreateTableRequest;
import com.restaurant.dto.response.RestaurantResponse;
import com.restaurant.dto.response.RestaurantResponse.TableResponse;

import java.time.LocalDate;
import java.util.List;

public interface RestaurantService {
    
    RestaurantResponse createRestaurant(CreateRestaurantRequest request);
    
    TableResponse createTable(Long restaurantId, CreateTableRequest request);
    
    List<RestaurantResponse> getAllRestaurants();
    
    RestaurantResponse getRestaurantById(Long id);
    
    List<TableResponse> getRestaurantTables(Long restaurantId);
    
    List<String> checkAvailability(Long restaurantId, LocalDate date);
}

