package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.CreateRestaurantRequest;
import com.restaurant.reservation_api.dto.RestaurantResponse;
import com.restaurant.reservation_api.exception.ConflictException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.model.Restaurant;
import com.restaurant.reservation_api.repository.RestaurantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class RestaurantService {
    
    private final RestaurantRepository restaurantRepository;
    
    @Autowired
    public RestaurantService(RestaurantRepository restaurantRepository) {
        this.restaurantRepository = restaurantRepository;
    }
    
    public RestaurantResponse createRestaurant(CreateRestaurantRequest request) {
        // Check if restaurant with same name and city already exists
        if (restaurantRepository.existsByNameAndCity(request.getName(), request.getCity())) {
            throw new ConflictException("Restaurant with name '" + request.getName() + "' already exists in " + request.getCity());
        }
        
        // Validate opening and closing times
        validateRestaurantHours(request.getOpeningTime(), request.getClosingTime());
        
        Restaurant restaurant = new Restaurant(
            request.getName(),
            request.getAddress(),
            request.getCity(),
            request.getOpeningTime(),
            request.getClosingTime()
        );
        
        Restaurant savedRestaurant = restaurantRepository.save(restaurant);
        return mapToResponse(savedRestaurant);
    }
    
    public List<RestaurantResponse> getAllRestaurants() {
        return restaurantRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    public RestaurantResponse getRestaurantById(Long id) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant", id));
        return mapToResponse(restaurant);
    }
    
    public RestaurantResponse updateRestaurant(Long id, CreateRestaurantRequest request) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant", id));
        
        // Check for conflicts with other restaurants (excluding current one)
        if (restaurantRepository.existsByNameAndCity(request.getName(), request.getCity()) &&
            !restaurant.getName().equals(request.getName())) {
            throw new ConflictException("Restaurant with name '" + request.getName() + "' already exists in " + request.getCity());
        }
        
        validateRestaurantHours(request.getOpeningTime(), request.getClosingTime());
        
        restaurant.setName(request.getName());
        restaurant.setAddress(request.getAddress());
        restaurant.setCity(request.getCity());
        restaurant.setOpeningTime(request.getOpeningTime());
        restaurant.setClosingTime(request.getClosingTime());
        
        Restaurant updatedRestaurant = restaurantRepository.save(restaurant);
        return mapToResponse(updatedRestaurant);
    }
    
    public void deleteRestaurant(Long id) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant", id));
        
        // Check if restaurant has active reservations
        if (!restaurant.getTables().isEmpty()) {
            throw new ConflictException("Cannot delete restaurant with existing tables");
        }
        
        restaurantRepository.delete(restaurant);
    }
    
    public List<RestaurantResponse> searchRestaurants(String keyword) {
        return restaurantRepository.searchByNameOrCity(keyword)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    public List<RestaurantResponse> getRestaurantsByCity(String city) {
        return restaurantRepository.findByCity(city)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    private void validateRestaurantHours(java.time.LocalTime openingTime, java.time.LocalTime closingTime) {
        if (openingTime.isAfter(closingTime)) {
            throw new IllegalArgumentException("Opening time must be before closing time");
        }
        
        if (openingTime.equals(closingTime)) {
            throw new IllegalArgumentException("Opening and closing times cannot be the same");
        }
    }
    
    private RestaurantResponse mapToResponse(Restaurant restaurant) {
        return new RestaurantResponse(
            restaurant.getId(),
            restaurant.getName(),
            restaurant.getAddress(),
            restaurant.getCity(),
            restaurant.getOpeningTime(),
            restaurant.getClosingTime(),
            restaurant.getTables().size()
        );
    }
}