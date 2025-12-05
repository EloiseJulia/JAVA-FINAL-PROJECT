package com._3.demoreservation_api.service;

import com._3.demoreservation_api.dto.CreateRestaurantRequest;
import com._3.demoreservation_api.dto.CreateTableRequest;
import com._3.demoreservation_api.dto.RestaurantResponse;
import com._3.demoreservation_api.dto.TableResponse;
import com._3.demoreservation_api.exception.ResourceNotFoundException;
import com._3.demoreservation_api.model.Restaurant;
import com._3.demoreservation_api.model.Table;
import com._3.demoreservation_api.repository.RestaurantRepository;
import com._3.demoreservation_api.repository.TableRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;
    private final TableRepository tableRepository;

    public RestaurantService(RestaurantRepository restaurantRepository, TableRepository tableRepository) {
        this.restaurantRepository = restaurantRepository;
        this.tableRepository = tableRepository;
    }

    public List<RestaurantResponse> getAllRestaurants() {
        return restaurantRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public RestaurantResponse createRestaurant(CreateRestaurantRequest request) {
        Restaurant restaurant = new Restaurant();
        restaurant.setName(request.getName());
        restaurant.setAddress(request.getAddress());
        restaurant.setPhone(request.getPhone());

        Restaurant saved = restaurantRepository.save(restaurant);

        return mapToResponse(saved);
    }

    public TableResponse addTable(Long restaurantId, CreateTableRequest request) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with id: " + restaurantId));

        Table table = new Table();
        table.setTableNumber(request.getTableNumber());
        table.setCapacity(request.getCapacity());
        table.setRestaurant(restaurant);

        Table savedTable = tableRepository.save(table);

        return new TableResponse(savedTable.getId(), savedTable.getTableNumber(), savedTable.getCapacity());
    }

    private RestaurantResponse mapToResponse(Restaurant restaurant) {
        return new RestaurantResponse(
                restaurant.getId(),
                restaurant.getName(),
                restaurant.getAddress(),
                restaurant.getPhone()
        );
    }
}