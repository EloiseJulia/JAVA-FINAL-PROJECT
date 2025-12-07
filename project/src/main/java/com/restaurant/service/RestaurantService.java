package com.restaurant.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.restaurant.exception.ResourceNotFoundException;
import com.restaurant.exception.BadRequestException;
import com.restaurant.model.Restaurant;
import com.restaurant.repository.RestaurantRepository;

import java.time.LocalTime;
import java.util.List;

@Service
public class RestaurantService {

    @Autowired
    private RestaurantRepository restaurantRepository;

    public Restaurant getRestaurantById(Long restaurantId) {
        return restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));
    }

    public List<Restaurant> getAllRestaurants() {
        return restaurantRepository.findAll();
    }

    public Restaurant createRestaurant(String name, String address, String phone,
                                    LocalTime openingTime, LocalTime closingTime) {

        if (name == null || name.isBlank()) {
            throw new BadRequestException("Restaurant name is required");
        }
        if (openingTime == null || closingTime == null || closingTime.isBefore(openingTime)) {
            throw new BadRequestException("Invalid opening or closing time");
        }

        Restaurant restaurant = new Restaurant();
        restaurant.setName(name);
        restaurant.setAddress(address);
        restaurant.setPhone(phone);
        restaurant.setOpeningTime(openingTime);
        restaurant.setClosingTime(closingTime);

        return restaurantRepository.save(restaurant);
    }

    public Restaurant updateRestaurant(Long restaurantId, String name, String address, String phone,
                                       LocalTime openingTime, LocalTime closingTime) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));

        if (name != null && !name.isBlank()) restaurant.setName(name);
        if (address != null) restaurant.setAddress(address);
        if (phone != null) restaurant.setPhone(phone);

        if (openingTime != null && closingTime != null && !closingTime.isBefore(openingTime)) {
            restaurant.setOpeningTime(openingTime);
            restaurant.setClosingTime(closingTime);
        }

        return restaurantRepository.save(restaurant);
    }

    public void deleteRestaurant(Long restaurantId) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));

        restaurantRepository.delete(restaurant);
    }
}
