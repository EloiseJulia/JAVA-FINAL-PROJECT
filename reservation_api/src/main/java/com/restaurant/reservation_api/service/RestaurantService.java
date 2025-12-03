package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.model.entity.Restaurant;
import com.restaurant.reservation_api.model.entity.RestaurantTable;
import com.restaurant.reservation_api.repository.RestaurantRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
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
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with id: " + id));
    }
@Transactional
    public Restaurant createRestaurant(Restaurant restaurant) {
        // 如果传入了桌子，需要设置双向关联关系，否则桌子的 restaurant_id 会为空
        if (restaurant.getTables() != null) {
            for (RestaurantTable table : restaurant.getTables()) {
                table.setRestaurant(restaurant);
            }
        }
        return restaurantRepository.save(restaurant);
    }
}