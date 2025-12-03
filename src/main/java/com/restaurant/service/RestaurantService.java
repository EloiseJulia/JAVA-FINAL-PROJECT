package com.restaurant.service;

import com.restaurant.dto.request.RestaurantRequest;
import com.restaurant.dto.response.RestaurantResponse;
import com.restaurant.exception.ResourceNotFoundException;
import com.restaurant.model.Restaurant;
import com.restaurant.model.RestaurantTable;
import com.restaurant.repository.RestaurantRepository;
import com.restaurant.repository.RestaurantTableRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class RestaurantService {
    private final RestaurantRepository restaurantRepository;
    private final RestaurantTableRepository tableRepository;
    
    public RestaurantService(RestaurantRepository restaurantRepository, 
                            RestaurantTableRepository tableRepository) {
        this.restaurantRepository = restaurantRepository;
        this.tableRepository = tableRepository;
    }
    
    public List<RestaurantResponse> getAllRestaurants() {
        return restaurantRepository.findAll().stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
    
    public RestaurantResponse getRestaurantById(Long id) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with id: " + id));
        return convertToResponse(restaurant);
    }
    
    public RestaurantResponse createRestaurant(RestaurantRequest request) {
        Restaurant restaurant = new Restaurant(
            request.getName(),
            request.getAddress(),
            request.getOpeningTime(),
            request.getClosingTime()
        );
        restaurant.setPhone(request.getPhone());
        restaurant.setDescription(request.getDescription());
        
        Restaurant saved = restaurantRepository.save(restaurant);
        return convertToResponse(saved);
    }
    
    public RestaurantTable addTableToRestaurant(Long restaurantId, String tableNumber, Integer capacity, String description) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));
        
        RestaurantTable table = new RestaurantTable(tableNumber, capacity, restaurant);
        table.setDescription(description);
        
        return tableRepository.save(table);
    }
    
    public List<RestaurantTable> getRestaurantTables(Long restaurantId) {
        return tableRepository.findByRestaurantId(restaurantId);
    }
    
    private RestaurantResponse convertToResponse(Restaurant restaurant) {
        return new RestaurantResponse(
            restaurant.getId(),
            restaurant.getName(),
            restaurant.getAddress(),
            restaurant.getPhone(),
            restaurant.getOpeningTime(),
            restaurant.getClosingTime(),
            restaurant.getDescription()
        );
    }
}