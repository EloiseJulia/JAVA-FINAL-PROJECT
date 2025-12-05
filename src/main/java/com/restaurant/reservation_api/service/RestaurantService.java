package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.CreateRestaurantRequest;
import com.restaurant.reservation_api.dto.RestaurantResponse;
import com.restaurant.reservation_api.exception.ConflictException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.entity.Restaurant;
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
        // Check if restaurant with same name and address already exists
        if (restaurantRepository.existsByRestaurantNameAndRestaurantAddress(request.getName(), request.getAddress())) {
            throw new ConflictException("Restaurant with name '" + request.getName() + "' already exists at " + request.getAddress());
        }
        
        // Validate opening and closing times
        validateRestaurantHours(request.getOpeningTime(), request.getClosingTime());
        
        Restaurant restaurant = new Restaurant();
        restaurant.setRestaurantName(request.getName());
        restaurant.setRestaurantAddress(request.getAddress());
        restaurant.setRestaurantPhone(request.getPhone());
        restaurant.setOpenTime(request.getOpeningTime());
        restaurant.setCloseTime(request.getClosingTime());
        restaurant.setIsCrossDay(request.getOpeningTime().isAfter(request.getClosingTime()));
        
        Restaurant savedRestaurant = restaurantRepository.save(restaurant);
        return mapToResponse(savedRestaurant);
    }
    
    public List<RestaurantResponse> getAllRestaurants() {
        return restaurantRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    public RestaurantResponse getRestaurantById(Integer id) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant", id));
        return mapToResponse(restaurant);
    }
    
    public RestaurantResponse updateRestaurant(Integer id, CreateRestaurantRequest request) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant", id));
        
        // Check for conflicts with other restaurants (excluding current one)
        if (restaurantRepository.existsByRestaurantNameAndRestaurantAddress(request.getName(), request.getAddress()) &&
            !restaurant.getRestaurantName().equals(request.getName())) {
            throw new ConflictException("Restaurant with name '" + request.getName() + "' already exists at " + request.getAddress());
        }
        
        validateRestaurantHours(request.getOpeningTime(), request.getClosingTime());
        
        restaurant.setRestaurantName(request.getName());
        restaurant.setRestaurantAddress(request.getAddress());
        restaurant.setRestaurantPhone(request.getPhone());
        restaurant.setOpenTime(request.getOpeningTime());
        restaurant.setCloseTime(request.getClosingTime());
        restaurant.setIsCrossDay(request.getOpeningTime().isAfter(request.getClosingTime()));
        
        Restaurant updatedRestaurant = restaurantRepository.save(restaurant);
        return mapToResponse(updatedRestaurant);
    }
    
    public void deleteRestaurant(Integer id) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant", id));
        
        // Check if restaurant has tables
        if (!restaurant.getDiningTables().isEmpty()) {
            throw new ConflictException("Cannot delete restaurant with existing tables");
        }
        
        restaurantRepository.delete(restaurant);
    }
    
    public List<RestaurantResponse> searchRestaurants(String keyword) {
        return restaurantRepository.searchByNameOrAddress(keyword)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    public List<RestaurantResponse> getRestaurantsByAddress(String address) {
        return restaurantRepository.findByRestaurantAddressContaining(address)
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
            restaurant.getRestaurantId(),
            restaurant.getRestaurantName(),
            restaurant.getRestaurantAddress(),
            restaurant.getRestaurantPhone(),
            restaurant.getOpenTime(),
            restaurant.getCloseTime(),
            restaurant.getDiningTables().size()
        );
    }
}