package com.restaurant.reservation.service;

import com.restaurant.reservation.dto.request.CreateRestaurantRequest;
import com.restaurant.reservation.dto.request.CreateTableRequest;
import com.restaurant.reservation.dto.response.RestaurantResponse;
import com.restaurant.reservation.dto.response.TableResponse;
import com.restaurant.reservation.exception.ConflictException;
import com.restaurant.reservation.exception.ResourceNotFoundException;
import com.restaurant.reservation.model.Restaurant;
import com.restaurant.reservation.model.RestaurantTable;
import com.restaurant.reservation.repository.RestaurantRepository;
import com.restaurant.reservation.repository.RestaurantTableRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;
    private final RestaurantTableRepository tableRepository;

    public RestaurantService(RestaurantRepository restaurantRepository, RestaurantTableRepository tableRepository) {
        this.restaurantRepository = restaurantRepository;
        this.tableRepository = tableRepository;
    }

    @Transactional
    public RestaurantResponse createRestaurant(CreateRestaurantRequest request) {
        Restaurant restaurant = new Restaurant(
            request.getName(),
            request.getAddress(),
            request.getPhoneNumber(),
            request.getEmail(),
            request.getOpeningTime(),
            request.getClosingTime()
        );
        Restaurant savedRestaurant = restaurantRepository.save(restaurant);
        return mapToRestaurantResponse(savedRestaurant);
    }

    public List<RestaurantResponse> getAllRestaurants() {
        return restaurantRepository.findAll().stream()
            .map(this::mapToRestaurantResponse)
            .collect(Collectors.toList());
    }

    public RestaurantResponse getRestaurantById(Long id) {
        Restaurant restaurant = restaurantRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with id: " + id));
        return mapToRestaurantResponse(restaurant);
    }

    @Transactional
    public TableResponse addTable(Long restaurantId, CreateTableRequest request) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
            .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with id: " + restaurantId));

        // Check for duplicate table number in the same restaurant
        boolean exists = restaurant.getTables().stream()
            .anyMatch(t -> t.getTableNumber().equals(request.getTableNumber()));
        
        if (exists) {
            throw new ConflictException("Table number " + request.getTableNumber() + " already exists in this restaurant");
        }

        RestaurantTable table = new RestaurantTable(
            request.getTableNumber(),
            request.getCapacity(),
            restaurant
        );
        
        restaurant.addTable(table);
        RestaurantTable savedTable = tableRepository.save(table); // Explicit save though cascade covers it
        
        return mapToTableResponse(savedTable);
    }

    private RestaurantResponse mapToRestaurantResponse(Restaurant restaurant) {
        RestaurantResponse response = new RestaurantResponse();
        response.setId(restaurant.getId());
        response.setName(restaurant.getName());
        response.setAddress(restaurant.getAddress());
        response.setPhoneNumber(restaurant.getPhoneNumber());
        response.setEmail(restaurant.getEmail());
        response.setOpeningTime(restaurant.getOpeningTime());
        response.setClosingTime(restaurant.getClosingTime());
        
        List<TableResponse> tableResponses = restaurant.getTables().stream()
            .map(this::mapToTableResponse)
            .collect(Collectors.toList());
        response.setTables(tableResponses);
        
        return response;
    }

    private TableResponse mapToTableResponse(RestaurantTable table) {
        TableResponse response = new TableResponse();
        response.setId(table.getId());
        response.setTableNumber(table.getTableNumber());
        response.setCapacity(table.getCapacity());
        return response;
    }
}

