package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.config.ApplicationConstants;
import com.restaurant.reservation_api.dto.request.CreateRestaurantRequest;
import com.restaurant.reservation_api.dto.response.RestaurantResponse;
import com.restaurant.reservation_api.exception.BadRequestException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.model.Restaurant;
import com.restaurant.reservation_api.model.RestaurantTable;
import com.restaurant.reservation_api.repository.RestaurantRepository;
import com.restaurant.reservation_api.repository.RestaurantTableRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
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

    public RestaurantResponse createRestaurant(CreateRestaurantRequest request) {
        validateOpeningHours(request.getOpeningTime(), request.getClosingTime());
        Restaurant restaurant = new Restaurant(
            request.getName(),
            request.getAddress(),
            request.getPhone(),
            request.getOpeningTime(),
            request.getClosingTime()
        );
        
        Restaurant savedRestaurant = restaurantRepository.save(restaurant);
        return mapToResponse(savedRestaurant);
    }
    
    @Transactional(readOnly = true)
    public RestaurantResponse getRestaurantById(Long id) {
        Restaurant restaurant = restaurantRepository.findById(id)
            .orElseThrow(() -> ResourceNotFoundException.forRestaurant(id));
        
        return mapToResponse(restaurant);
    }

    @Transactional(readOnly = true)
    public List<RestaurantResponse> getAllRestaurants() {
        return restaurantRepository.findAll().stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public boolean checkAvailability(Long restaurantId, java.time.LocalDate date) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
            .orElseThrow(() -> ResourceNotFoundException.forRestaurant(restaurantId));

        List<RestaurantTable> tables = tableRepository.findByRestaurantId(restaurantId);
        return !tables.isEmpty();
    }
    

    private void validateOpeningHours(LocalTime openingTime, LocalTime closingTime) {
        if (openingTime.isAfter(closingTime) || openingTime.equals(closingTime)) {
            throw new BadRequestException(
                "Opening time must be before closing time"
            );
        }
        
        long hoursOpen = java.time.Duration.between(openingTime, closingTime).toHours();
        if (hoursOpen < ApplicationConstants.RESTAURANT_MIN_OPENING_HOURS) {
            throw new BadRequestException(
                String.format("Restaurant must be open for at least %d hours",
                    ApplicationConstants.RESTAURANT_MIN_OPENING_HOURS)
            );
        }
        
 
        if (hoursOpen > ApplicationConstants.RESTAURANT_MAX_OPENING_HOURS) {
            throw new BadRequestException(
                String.format("Restaurant cannot be open for more than %d hours",
                    ApplicationConstants.RESTAURANT_MAX_OPENING_HOURS)
            );
        }
    }

    private RestaurantResponse mapToResponse(Restaurant restaurant) {
        List<RestaurantTable> tables = tableRepository.findByRestaurantId(restaurant.getId());
        Integer totalTables = tables.size();
        LocalTime currentTime = LocalTime.now();
        Boolean isOpenNow = restaurant.isOpenAt(currentTime);
        
        return RestaurantResponse.builder()
            .id(restaurant.getId())
            .name(restaurant.getName())
            .address(restaurant.getAddress())
            .phone(restaurant.getPhone())
            .openingTime(restaurant.getOpeningTime())
            .closingTime(restaurant.getClosingTime())
            .totalTables(totalTables)
            .isOpenNow(isOpenNow)
            .build();
    }

    @Transactional(readOnly = true)
    public List<RestaurantTable> getRestaurantTables(Long restaurantId) {
        restaurantRepository.findById(restaurantId)
            .orElseThrow(() -> ResourceNotFoundException.forRestaurant(restaurantId));
        
        return tableRepository.findByRestaurantId(restaurantId);
    }
    
    @Transactional(readOnly = true)
    public List<RestaurantTable> findTablesByCapacity(Long restaurantId, Integer numberOfGuests) {
        restaurantRepository.findById(restaurantId)
            .orElseThrow(() -> ResourceNotFoundException.forRestaurant(restaurantId));
        
        return tableRepository.findAvailableTablesByRestaurantIdAndGuests(
            restaurantId, numberOfGuests
        );
    }
}