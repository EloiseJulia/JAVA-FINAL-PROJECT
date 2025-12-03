package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.model.Restaurant;
import com.restaurant.reservation_api.dto.response.RestaurantResponse;
import com.restaurant.reservation_api.dto.response.RestaurantTableResponse;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.repository.RestaurantRepository;
import com.restaurant.reservation_api.util.AppConstants;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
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
                .orElseThrow(() -> new ResourceNotFoundException(AppConstants.RESTAURANT_NOT_FOUND + id));
        return mapToResponse(restaurant);
    }

    private RestaurantResponse mapToResponse(Restaurant restaurant) {
        RestaurantResponse response = new RestaurantResponse();
        response.setId(restaurant.getId());
        response.setName(restaurant.getName());
        response.setAddress(restaurant.getAddress());
        response.setPhoneNumber(restaurant.getPhoneNumber());
        response.setOpeningTime(restaurant.getOpeningTime());
        response.setClosingTime(restaurant.getClosingTime());

        if (restaurant.getTables() != null) {
            List<RestaurantTableResponse> tableResponses = restaurant.getTables().stream()
                    .map(table -> {
                        RestaurantTableResponse tr = new RestaurantTableResponse();
                        tr.setId(table.getId());
                        tr.setTableNumber(table.getTableNumber());
                        tr.setCapacity(table.getCapacity());
                        return tr;
                    })
                    .collect(Collectors.toList());
            response.setTables(tableResponses);
        }

        return response;
    }
}