package com.restaurant.restaurant_api.service.impl;

import com.restaurant.restaurant_api.model.entity.Restaurant;
import com.restaurant.restaurant_api.model.embeddable.OperatingHours;
import com.restaurant.restaurant_api.repository.RestaurantRepository;
import com.restaurant.restaurant_api.exception.ResourceNotFoundException;
import com.restaurant.restaurant_api.exception.ConflictException;
import com.restaurant.restaurant_api.exception.error.ErrorMessages;
import com.restaurant.restaurant_api.service.RestaurantService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RestaurantServiceImpl implements RestaurantService {

    private final RestaurantRepository restaurantRepository;

    @Autowired
    public RestaurantServiceImpl(RestaurantRepository restaurantRepository) {
        this.restaurantRepository = restaurantRepository;
    }

    @Override
    public Restaurant createRestaurant(Restaurant restaurant) {
        if (restaurantRepository.existsByName(restaurant.getName())) {
            throw new ConflictException(
                    String.format(ErrorMessages.RESTAURANT_NOT_FOUND_BY_NAME, restaurant.getName()));
        }
        return restaurantRepository.save(restaurant);
    }

    @Override
    public Restaurant getRestaurantById(Long restaurantId) {
        return restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format(ErrorMessages.RESTAURANT_NOT_FOUND, restaurantId)));
    }

    @Override
    public List<Restaurant> getAllRestaurants() {
        return restaurantRepository.findAll();
    }

    @Override
    public boolean isRestaurantOpen(Long restaurantId, String dateTime) {
        Restaurant restaurant = getRestaurantById(restaurantId);
        return isWithinOperatingHours(restaurant.getOperatingHours(), dateTime);
    }

    private boolean isWithinOperatingHours(OperatingHours operatingHours, String dateTime) {
        return dateTime.compareTo(operatingHours.getOpenTime()) >= 0
                && dateTime.compareTo(operatingHours.getCloseTime()) <= 0;
    }

    @Override
    public void updateRestaurant(Long restaurantId, Restaurant updatedRestaurant) {
        Restaurant existingRestaurant = getRestaurantById(restaurantId);
        existingRestaurant.setName(updatedRestaurant.getName());
        existingRestaurant.setAddress(updatedRestaurant.getAddress());
        existingRestaurant.setPhone(updatedRestaurant.getPhone());
        existingRestaurant.setOperatingHours(updatedRestaurant.getOperatingHours());

        restaurantRepository.save(existingRestaurant);
    }
}
