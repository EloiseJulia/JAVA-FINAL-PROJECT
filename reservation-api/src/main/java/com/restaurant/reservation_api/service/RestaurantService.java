package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.response.AvailabilitySlotResponse;
import com.restaurant.reservation_api.dto.response.RestaurantSummaryResponse;
import com.restaurant.reservation_api.model.Restaurant;

import java.time.LocalDate;
import java.util.List;

public interface RestaurantService {
    List<RestaurantSummaryResponse> getAllRestaurants();
    Restaurant getRestaurantById(Long id);
    List<AvailabilitySlotResponse> checkAvailability(Long restaurantId, LocalDate date);
}