package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.entity.Restaurant;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.repository.RestaurantRepository;
import org.springframework.stereotype.Service;
import java.util.Objects;
import java.util.List;

@Service
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;

    public RestaurantService(RestaurantRepository restaurantRepository) {
        this.restaurantRepository = restaurantRepository;
    }

    // 获取所有餐厅
    public List<Restaurant> getAllRestaurants() {
        return restaurantRepository.findAll();
    }

    // 获取单个餐厅详情
    public Restaurant getRestaurantById(Long id) {
        return restaurantRepository.findById(Objects.requireNonNull(id))
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with ID: " + id));
    }
}