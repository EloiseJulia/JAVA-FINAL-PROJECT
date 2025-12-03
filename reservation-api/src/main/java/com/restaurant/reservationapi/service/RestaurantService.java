// service/RestaurantService.java
package com.restaurant.reservationapi.service;

import com.restaurant.reservationapi.dto.response.RestaurantResponse;
import com.restaurant.reservationapi.dto.response.TableResponse;
import com.restaurant.reservationapi.exception.ResourceNotFoundException;
import com.restaurant.reservationapi.model.Restaurant;
import com.restaurant.reservationapi.model.DiningTable;
import com.restaurant.reservationapi.repository.RestaurantRepository;
import com.restaurant.reservationapi.repository.TableRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RestaurantService {

    @Autowired
    private RestaurantRepository restaurantRepository;

    @Autowired
    private TableRepository tableRepository;

    public List<RestaurantResponse> getAllRestaurants() {
        return restaurantRepository.findAll().stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    public RestaurantResponse getRestaurantById(Long id) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("餐厅不存在，ID: " + id));
        return convertToResponse(restaurant);
    }

    public List<TableResponse> getRestaurantTables(Long restaurantId) {
        if (!restaurantRepository.existsById(restaurantId)) {
            throw new ResourceNotFoundException("餐厅不存在，ID: " + restaurantId);
        }

        return tableRepository.findByRestaurantId(restaurantId).stream()
                .map(this::convertToTableResponse)
                .collect(Collectors.toList());
    }

    private RestaurantResponse convertToResponse(Restaurant restaurant) {
        return new RestaurantResponse(
                restaurant.getId(),
                restaurant.getName(),
                restaurant.getAddress(),
                restaurant.getPhoneNumber(),
                restaurant.getOpeningTime(),
                restaurant.getClosingTime()
        );
    }

    private TableResponse convertToTableResponse(DiningTable table) {
        RestaurantResponse restaurantResponse = convertToResponse(table.getRestaurant());
        return new TableResponse(table.getId(), table.getTableNumber(),
                table.getCapacity(), restaurantResponse);
    }
}