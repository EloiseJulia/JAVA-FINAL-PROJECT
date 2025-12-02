package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.model.Restaurant;
import com.restaurant.reservation_api.repository.RestaurantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.List;

/**
 * Service class for Restaurant business logic
 * Handles restaurant operations and validations
 */
@Service
@Transactional
public class RestaurantService {
    private static final String RESTAURANT_NOT_FOUND = "Restaurant not found with id: ";
    private static final int OPENING_TIME_HOUR_MIN = 0;
    private static final int CLOSING_TIME_HOUR_MAX = 23;

    @Autowired
    private RestaurantRepository restaurantRepository;

    /**
     * Get all restaurants
     * 
     * @return list of all restaurants
     */
    public List<Restaurant> getAllRestaurants() {
        return restaurantRepository.findAll();
    }

    /**
     * Get a restaurant by ID
     * 
     * @param id the restaurant ID
     * @return the restaurant
     * @throws ResourceNotFoundException if restaurant not found
     */
    public Restaurant getRestaurantById(Long id) {
        return restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant", id));
    }

    /**
     * Create a new restaurant
     * Validates opening and closing times
     * 
     * @param restaurant the restaurant to create
     * @return the created restaurant
     * @throws IllegalArgumentException if business hours are invalid
     */
    public Restaurant createRestaurant(Restaurant restaurant) {
        validateBusinessHours(restaurant.getOpeningTime(), restaurant.getClosingTime());
        return restaurantRepository.save(restaurant);
    }

    /**
     * Update an existing restaurant
     * 
     * @param id                the restaurant ID
     * @param restaurantDetails the updated restaurant details
     * @return the updated restaurant
     * @throws ResourceNotFoundException if restaurant not found
     * @throws IllegalArgumentException  if business hours are invalid
     */
    public Restaurant updateRestaurant(Long id, Restaurant restaurantDetails) {
        Restaurant restaurant = getRestaurantById(id);

        if (restaurantDetails.getName() != null) {
            restaurant.setName(restaurantDetails.getName());
        }
        if (restaurantDetails.getAddress() != null) {
            restaurant.setAddress(restaurantDetails.getAddress());
        }
        if (restaurantDetails.getPhoneNumber() != null) {
            restaurant.setPhoneNumber(restaurantDetails.getPhoneNumber());
        }
        if (restaurantDetails.getOpeningTime() != null) {
            restaurant.setOpeningTime(restaurantDetails.getOpeningTime());
        }
        if (restaurantDetails.getClosingTime() != null) {
            restaurant.setClosingTime(restaurantDetails.getClosingTime());
        }

        validateBusinessHours(restaurant.getOpeningTime(), restaurant.getClosingTime());
        return restaurantRepository.save(restaurant);
    }

    /**
     * Delete a restaurant by ID
     * 
     * @param id the restaurant ID
     * @throws ResourceNotFoundException if restaurant not found
     */
    public void deleteRestaurant(Long id) {
        Restaurant restaurant = getRestaurantById(id);
        restaurantRepository.delete(restaurant);
    }

    /**
     * Find a restaurant by name
     * 
     * @param name the restaurant name
     * @return the restaurant if found, null otherwise
     */
    public Restaurant findByName(String name) {
        return restaurantRepository.findByName(name);
    }

    /**
     * Validate business hours
     * Ensures opening time is before closing time and both are within valid range
     * 
     * @param openingTime the opening time
     * @param closingTime the closing time
     * @throws IllegalArgumentException if times are invalid
     */
    private void validateBusinessHours(LocalTime openingTime, LocalTime closingTime) {
        if (openingTime == null || closingTime == null) {
            throw new IllegalArgumentException("Opening time and closing time cannot be null");
        }

        if (openingTime.isAfter(closingTime)) {
            throw new IllegalArgumentException("Opening time must be before closing time");
        }

        if (openingTime.getHour() < OPENING_TIME_HOUR_MIN || closingTime.getHour() > CLOSING_TIME_HOUR_MAX) {
            throw new IllegalArgumentException("Business hours must be between 00:00 and 23:59");
        }
    }
}
