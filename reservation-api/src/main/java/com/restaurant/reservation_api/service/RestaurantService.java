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
import com.restaurant.reservation_api.util.ResponseMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class RestaurantService {
    
    private final RestaurantRepository restaurantRepository;
    private final RestaurantTableRepository tableRepository;
    private final ResponseMapper responseMapper;
    

    public RestaurantService(RestaurantRepository restaurantRepository,
                            RestaurantTableRepository tableRepository,
                            ResponseMapper responseMapper) {
        this.restaurantRepository = restaurantRepository;
        this.tableRepository = tableRepository;
        this.responseMapper = responseMapper;
    }

    
    public RestaurantResponse createRestaurant(CreateRestaurantRequest request) {
        validateOpeningHours(request.getOpeningTime(), request.getClosingTime());
        
        Restaurant restaurant = createRestaurantFromRequest(request);
        Restaurant savedRestaurant = restaurantRepository.save(restaurant);
        
        return mapToResponse(savedRestaurant);
    }
    

    @Transactional(readOnly = true)
    public RestaurantResponse getRestaurantById(Long id) {
        Restaurant restaurant = findRestaurantById(id);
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
        Restaurant restaurant = findRestaurantById(restaurantId);
        List<RestaurantTable> tables = tableRepository.findByRestaurantId(restaurantId);
        
        return !tables.isEmpty();
    }
    

    @Transactional(readOnly = true)
    public List<RestaurantTable> getRestaurantTables(Long restaurantId) {
        findRestaurantById(restaurantId); // Validate restaurant exists
        return tableRepository.findByRestaurantId(restaurantId);
    }
    

    @Transactional(readOnly = true)
    public List<RestaurantTable> findTablesByCapacity(Long restaurantId, Integer numberOfGuests) {
        findRestaurantById(restaurantId); // Validate restaurant exists
        
        return tableRepository.findAvailableTablesByRestaurantIdAndGuests(
            restaurantId, numberOfGuests
        );
    }
    

    private void validateOpeningHours(LocalTime openingTime, LocalTime closingTime) {
        validateOpeningBeforeClosing(openingTime, closingTime);
        validateMinimumOpeningHours(openingTime, closingTime);
        validateMaximumOpeningHours(openingTime, closingTime);
    }
    

    private void validateOpeningBeforeClosing(LocalTime openingTime, LocalTime closingTime) {
        if (openingTime.isAfter(closingTime) || openingTime.equals(closingTime)) {
            throw new BadRequestException(
                "Opening time must be before closing time"
            );
        }
    }
    

    private void validateMinimumOpeningHours(LocalTime openingTime, LocalTime closingTime) {
        long hoursOpen = Duration.between(openingTime, closingTime).toHours();
        if (hoursOpen < ApplicationConstants.RESTAURANT_MIN_OPENING_HOURS) {
            throw new BadRequestException(
                String.format("Restaurant must be open for at least %d hours",
                    ApplicationConstants.RESTAURANT_MIN_OPENING_HOURS)
            );
        }
    }
    

    private void validateMaximumOpeningHours(LocalTime openingTime, LocalTime closingTime) {
        long hoursOpen = Duration.between(openingTime, closingTime).toHours();
        if (hoursOpen > ApplicationConstants.RESTAURANT_MAX_OPENING_HOURS) {
            throw new BadRequestException(
                String.format("Restaurant cannot be open for more than %d hours",
                    ApplicationConstants.RESTAURANT_MAX_OPENING_HOURS)
            );
        }
    }

    private Restaurant createRestaurantFromRequest(CreateRestaurantRequest request) {
        return new Restaurant(
            request.getName(),
            request.getAddress(),
            request.getPhone(),
            request.getOpeningTime(),
            request.getClosingTime()
        );
    }
    
    private Restaurant findRestaurantById(Long id) {
        return restaurantRepository.findById(id)
            .orElseThrow(() -> ResourceNotFoundException.forRestaurant(id));
    }
    
    private RestaurantResponse mapToResponse(Restaurant restaurant) {
        return responseMapper.mapToRestaurantResponse(restaurant);
    }
}