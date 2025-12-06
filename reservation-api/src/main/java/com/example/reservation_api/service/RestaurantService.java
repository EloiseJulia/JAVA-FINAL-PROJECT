package com.example.reservation_api.service;

import java.util.List;

import com.example.reservation_api.dto.request.RestaurantRequest;
import com.example.reservation_api.dto.response.RestaurantResponse;

public interface RestaurantService {

    RestaurantResponse createRestaurant(RestaurantRequest request);

    List<RestaurantResponse> getAllRestaurants();

    RestaurantResponse getRestaurantById(Long id);

        @param 
        @return
     
    List<TableResponse> getTablesByRestaurantId(Long restaurantId); 



}