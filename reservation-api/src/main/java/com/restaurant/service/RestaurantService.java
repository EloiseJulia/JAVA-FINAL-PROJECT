package com.restaurant.service;

import com.restaurant.dto.RestaurantCreateRequest;
import com.restaurant.dto.RestaurantResponse;
import com.restaurant.dto.RestaurantTableRequest;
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

    public RestaurantResponse createRestaurant(RestaurantCreateRequest request) {
        Restaurant restaurant = new Restaurant();
        restaurant.setName(request.name());
        restaurant.setAddress(request.address());
        restaurant.setPhoneNumber(request.phoneNumber());
        restaurant.setOpenTime(request.openTime());
        restaurant.setCloseTime(request.closeTime());

        request.tables().forEach(tableRequest -> restaurant.addTable(mapToEntity(tableRequest)));

        Restaurant saved = restaurantRepository.save(restaurant);
        return mapToResponse(saved);
    }

    private RestaurantTable mapToEntity(RestaurantTableRequest request) {
        RestaurantTable table = new RestaurantTable();
        table.setTableNumber(request.tableNumber());
        table.setCapacity(request.capacity());
        return table;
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
