package com.restaurant.service;

import com.restaurant.dto.RestaurantResponse;
import com.restaurant.dto.RestaurantTableResponse;
import com.restaurant.entity.Restaurant;
import com.restaurant.entity.RestaurantTable;
import com.restaurant.exception.ResourceNotFoundException;
import com.restaurant.repository.RestaurantRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;

    public RestaurantService(RestaurantRepository restaurantRepository) {
        this.restaurantRepository = restaurantRepository;
    }

    public List<RestaurantResponse> getAllRestaurants() {
        return restaurantRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public RestaurantResponse getRestaurantById(Long id) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with id: " + id));
        return mapToResponse(restaurant);
    }

    private RestaurantResponse mapToResponse(Restaurant restaurant) {
        List<RestaurantTableResponse> tableResponses = restaurant.getTables().stream()
                .map(this::mapTableToResponse)
                .collect(Collectors.toList());

        return new RestaurantResponse(
                restaurant.getId(),
                restaurant.getName(),
                restaurant.getAddress(),
                restaurant.getPhoneNumber(),
                restaurant.getOpenTime(),
                restaurant.getCloseTime(),
                tableResponses
        );
    }

    private RestaurantTableResponse mapTableToResponse(RestaurantTable table) {
        return new RestaurantTableResponse(
                table.getId(),
                table.getTableNumber(),
                table.getCapacity()
        );
    }
}
