package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.CreateRestaurantRequest;
import com.restaurant.reservation_api.dto.response.RestaurantResponse;
import com.restaurant.reservation_api.dto.response.RestaurantSummaryResponse;
import com.restaurant.reservation_api.dto.response.TableResponse;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.model.Restaurant;
import com.restaurant.reservation_api.repository.RestaurantRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class RestaurantService {
    private final RestaurantRepository restaurantRepository;

    public RestaurantService(RestaurantRepository restaurantRepository) {
        this.restaurantRepository = restaurantRepository;
    }

    public RestaurantResponse createRestaurant(CreateRestaurantRequest request) {
        Restaurant restaurant = new Restaurant(
            request.name(),
            request.address(),
            request.phone(),
            request.openingTime(),
            request.closingTime()
        );
        Restaurant saved = restaurantRepository.save(restaurant);
        return mapToResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<RestaurantSummaryResponse> getAllRestaurants() {
        return restaurantRepository.findAll().stream()
            .map(this::mapToSummaryResponse)
            .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public RestaurantResponse getRestaurantById(Long id) {
        Restaurant restaurant = findRestaurantById(id);
        return mapToResponse(restaurant);
    }

    private Restaurant findRestaurantById(Long id) {
        return restaurantRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with id: " + id));
    }

    private RestaurantResponse mapToResponse(Restaurant restaurant) {
        List<TableResponse> tables = restaurant.getTables().stream()
            .map(table -> new TableResponse(
                table.getId(),
                table.getTableNumber(),
                table.getCapacity(),
                table.getRestaurant().getId()
            ))
            .collect(Collectors.toList());

        return new RestaurantResponse(
            restaurant.getId(),
            restaurant.getName(),
            restaurant.getAddress(),
            restaurant.getPhone(),
            restaurant.getOpeningTime(),
            restaurant.getClosingTime(),
            tables
        );
    }

    private RestaurantSummaryResponse mapToSummaryResponse(Restaurant restaurant) {
        return new RestaurantSummaryResponse(
            restaurant.getId(),
            restaurant.getName(),
            restaurant.getAddress(),
            restaurant.getPhone(),
            restaurant.getOpeningTime(),
            restaurant.getClosingTime()
        );
    }
}

