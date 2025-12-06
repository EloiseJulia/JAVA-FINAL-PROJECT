package com.restaurant.reservation_api.service;

import java.nio.file.OpenOption;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.model.RestaurantModel;
import com.restaurant.reservation_api.model.TableModel;
import com.restaurant.reservation_api.repository.RestaurantRepository;

@Service

public class RestaurantService {

    private final RestaurantRepository restaurantRepository;

    @Autowired
    public RestaurantService(RestaurantRepository restaurantRepository) {
        this.restaurantRepository = restaurantRepository;

    }

    // Get all restaurant in the system

    public List<RestaurantModel> getAllRestaurant() {
        return restaurantRepository.findAll();
    }

    // Get restaurant details including associated table information by restaurant
    // ID
    // If ID is empty return ResourceNotFoundException

    public RestaurantModel getRestaurantDetailsById(Long id) {
        Optional<RestaurantModel> restaurant = restaurantRepository.findById(id);
        if (restaurant.isEmpty()) {
            throw new ResourceNotFoundException("Restaurant with ID" + id + " not found");
        }

        RestaurantModel restaurantModel = restaurant.get();
        List<TableModel> tables = restaurantModel.getTables();
        tables.size();
        return restaurantModel;
    }

    // Check if there are available tables for reservation on the target date
    public boolean checkRestaurantStatus(Long Id, LocalDate targetDate) {
        Optional<RestaurantModel> restaurant = restaurantRepository.findById(Id);
        if (restaurant.isEmpty()) {
            throw new ResourceNotFoundException("Restaurant with ID" + id + "not found");
        }

        RestaurantModel restaurantModel = restaurant.get();
        List<TableModel> tables = restaurantModel.getTables();
        tables.size();

        return !tables.isEmpty();
    }
}