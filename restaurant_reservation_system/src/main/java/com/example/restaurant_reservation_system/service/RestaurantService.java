package com.example.restaurant_reservation_system.service;

import com.example.restaurant_reservation_system.exception.BusinessException;
import com.example.restaurant_reservation_system.model.Restaurant;
import com.example.restaurant_reservation_system.repository.RestaurantRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;

    public RestaurantService(RestaurantRepository restaurantRepository) {
        this.restaurantRepository = restaurantRepository;
    }

    public List<Restaurant> getAllRestaurants() {
        return restaurantRepository.findAll();
    }

    public Restaurant getRestaurantById(Long id) {
        return restaurantRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Restaurant not found with ID: " + id));
    }
}
