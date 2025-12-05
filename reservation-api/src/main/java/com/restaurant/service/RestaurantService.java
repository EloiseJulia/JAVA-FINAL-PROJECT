package com.restaurant.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.restaurant.exception.ResourceNotFoundException;  // 更新import
import com.restaurant.model.entity.Restaurant;
import com.restaurant.model.entity.RestaurantTable;  // 更新import
import com.restaurant.repository.RestaurantRepository;
import com.restaurant.repository.RestaurantTableRepository;

@Service
public class RestaurantService {
    private final RestaurantRepository restaurantRepository;
    private final RestaurantTableRepository restaurantTableRepository;  // 更新

    public RestaurantService(RestaurantRepository restaurantRepository, RestaurantTableRepository restaurantTableRepository) {  // 更新
        this.restaurantRepository = restaurantRepository;
        this.restaurantTableRepository = restaurantTableRepository;
    }

    public List<Restaurant> getAllRestaurants() {
        return restaurantRepository.findAll();
    }

    public Restaurant getRestaurantById(Long id) {
        return restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with id: " + id));
    }

    public List<RestaurantTable> getTablesByRestaurantId(Long restaurantId) {  // 更新返回类型
        if (!restaurantRepository.existsById(restaurantId)) {
            throw new ResourceNotFoundException("Restaurant not found with id: " + restaurantId);
        }
        return restaurantTableRepository.findByRestaurantId(restaurantId);  // 更新
    }

    public Restaurant createRestaurant(Restaurant restaurant) {
        return restaurantRepository.save(restaurant);
    }
}