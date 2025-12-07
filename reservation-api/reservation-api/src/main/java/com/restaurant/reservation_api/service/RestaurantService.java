package com.restaurant.reservation_api.service;

import com.restaurant.model.reservation_api.Restaurant;
import com.restaurant.repository.reservation_api.RestaurantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class RestaurantService {

    @Autowired
    private RestaurantRepository restaurantRepository;

    // Retrieve all restaurants
    public List<Restaurant> getAllRestaurants() {
        return restaurantRepository.findAll();
    }

    // Retrieve a restaurant by its ID
    public Restaurant getRestaurantById(Long id) {
        return restaurantRepository.findById(id).orElseThrow(() -> new RuntimeException("Restaurant not found"));
    }

    // Create a new restaurant
    public Restaurant createRestaurant(Restaurant restaurant) {
        // Add any validation logic for restaurant creation here
        return restaurantRepository.save(restaurant);
    }

    // Update an existing restaurant
    public Restaurant updateRestaurant(Long id, Restaurant restaurantDetails) {
        Restaurant restaurant = getRestaurantById(id);
        restaurant.setName(restaurantDetails.getName());
        restaurant.setAddress(restaurantDetails.getAddress());
        restaurant.setPhoneNumber(restaurantDetails.getPhoneNumber());
        // Update other fields as needed
        return restaurantRepository.save(restaurant);
    }

    // Delete a restaurant by its ID
    public void deleteRestaurant(Long id) {
        Restaurant restaurant = getRestaurantById(id);
        restaurantRepository.delete(restaurant);
    }

    // Retrieve availability for a specific restaurant on a specific date
    public List<String> getRestaurantAvailability(Long restaurantId, String date) {
        // Logic to check availability on a specific date can be added here
        return null; // Return a list of available time slots
    }
}
