package com.restaurant.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.restaurant.dto.request.AvailabilityRequest;
import com.restaurant.dto.response.AvailabilityResponse;
import com.restaurant.model.restaurant.Restaurant;
import com.restaurant.repository.RestaurantRepository;

import jakarta.transaction.Transactional;

@Service
@Transactional
public class RestaurantService {

    @Autowired
    private RestaurantRepository restaurantRepository;

    public List<Restaurant> getAllRestaurants() {
        return restaurantRepository.findAll();
    }

    public Restaurant getRestaurantById(Long id) {
        return restaurantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Restaurant not found"));
    }

    public AvailabilityResponse checkAvailability(Long restaurantId, AvailabilityRequest request) {
        Restaurant restaurant = getRestaurantById(restaurantId);
        AvailabilityResponse response = new AvailabilityResponse();
        response.setRestaurantId(restaurantId);
        response.setRestaurantName(restaurant.getName());
        response.setIsAvailable(true);
        return response;
    }
}
