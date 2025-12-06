// service/RestaurantService.java
package com.restaurant.service;

import com.restaurant.dto.request.CreateRestaurantRequest;
import com.restaurant.dto.response.RestaurantResponse;
import com.restaurant.dto.response.TableResponse;
import com.restaurant.exception.ResourceNotFoundException;
import com.restaurant.exception.ValidationException;
import com.restaurant.model.Restaurant;
import com.restaurant.model.RestaurantTable;
import com.restaurant.repository.RestaurantRepository;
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
        // Validate opening and closing times
        if (request.getOpeningTime().isAfter(request.getClosingTime())) {
            throw new ValidationException(
                "Opening time must be before closing time");
        }
        
        // Check if restaurant name already exists
        if (restaurantRepository.existsByNameIgnoreCase(request.getName())) {
            throw new ValidationException(
                "Restaurant name already exists");
        }
        
        Restaurant restaurant = new Restaurant(
            request.getName(),
            request.getAddress(),
            request.getPhone(),
            request.getEmail(),
            request.getOpeningTime(),
            request.getClosingTime()
        );
        
        Restaurant savedRestaurant = restaurantRepository.save(restaurant);
        return mapToRestaurantResponse(savedRestaurant);
    }
    
    public RestaurantResponse getRestaurantById(Long id) {
        Restaurant restaurant = findRestaurantById(id);
        return mapToRestaurantResponse(restaurant);
    }
    
    public List<RestaurantResponse> getAllRestaurants() {
        return restaurantRepository.findAll().stream()
            .map(this::mapToRestaurantResponse)
            .collect(Collectors.toList());
    }
    
    public RestaurantResponse updateRestaurant(Long id, CreateRestaurantRequest request) {
        Restaurant restaurant = findRestaurantById(id);
        
        // Update fields
        restaurant.setName(request.getName());
        restaurant.setAddress(request.getAddress());
        restaurant.setPhone(request.getPhone());
        restaurant.setEmail(request.getEmail());
        restaurant.setOpeningTime(request.getOpeningTime());
        restaurant.setClosingTime(request.getClosingTime());
        
        Restaurant updatedRestaurant = restaurantRepository.save(restaurant);
        return mapToRestaurantResponse(updatedRestaurant);
    }
    
    public void deleteRestaurant(Long id) {
        Restaurant restaurant = findRestaurantById(id);
        
        // Check if restaurant has tables
        if (!restaurant.getTables().isEmpty()) {
            throw new ValidationException(
                "Cannot delete restaurant with existing tables");
        }
        
        restaurantRepository.delete(restaurant);
    }
    
    public Restaurant findRestaurantById(Long id) {
        return restaurantRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Restaurant", id));
    }
    
    private RestaurantResponse mapToRestaurantResponse(Restaurant restaurant) {
        RestaurantResponse response = new RestaurantResponse();
        response.setId(restaurant.getId());
        response.setName(restaurant.getName());
        response.setAddress(restaurant.getAddress());
        response.setPhone(restaurant.getPhone());
        response.setEmail(restaurant.getEmail());
        response.setOpeningTime(restaurant.getOpeningTime());
        response.setClosingTime(restaurant.getClosingTime());
        response.setTableCount(restaurant.getTables().size());
        
        // Map tables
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
        response.setRestaurantId(table.getRestaurant().getId());
        response.setRestaurantName(table.getRestaurant().getName());
        return response;
    }
}