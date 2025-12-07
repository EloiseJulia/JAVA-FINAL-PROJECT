package com.restaurant.service;

import com.restaurant.model.Restaurant;
import com.restaurant.repository.RestaurantRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service for restaurant operations.
 */
@Service
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;

    public RestaurantService(RestaurantRepository restaurantRepository) {
        this.restaurantRepository = restaurantRepository;
    }

    /**
     * Create a new restaurant.
     */
    public Restaurant createRestaurant(Restaurant restaurant) {
        boolean exists = restaurantRepository.existsByNameAndAddress(
                restaurant.getName(),
                restaurant.getAddress());

        if (exists) {
            throw new IllegalArgumentException("Restaurant already exists with same name and address.");
        }

        return restaurantRepository.save(restaurant);
    }

    /**
     * Get all restaurants.
     */
    public List<Restaurant> getAllRestaurants() {
        return restaurantRepository.findAll();
    }

    /**
     * Get restaurant by ID.
     */
    public Restaurant getRestaurantById(Long id) {
        return restaurantRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Restaurant not found"));
    }

    /**
     * Search restaurants by name.
     */
    public List<Restaurant> searchByName(String keyword) {
        return restaurantRepository.findByNameContainingIgnoreCase(keyword);
    }

    /**
     * Search restaurants by address.
     */
    public List<Restaurant> searchByAddress(String keyword) {
        return restaurantRepository.findByAddressContainingIgnoreCase(keyword);
    }

    /**
     * Update restaurant info.
     */
    public Restaurant updateRestaurant(Long id, Restaurant updated) {
        Restaurant restaurant = getRestaurantById(id);

        restaurant.setName(updated.getName());
        restaurant.setAddress(updated.getAddress());
        restaurant.setPhone(updated.getPhone());
        restaurant.setOpeningTime(updated.getOpeningTime());
        restaurant.setClosingTime(updated.getClosingTime());

        return restaurantRepository.save(restaurant);
    }

    /**
     * Delete a restaurant.
     */
    public void deleteRestaurant(Long id) {
        restaurantRepository.deleteById(id);
    }
}
