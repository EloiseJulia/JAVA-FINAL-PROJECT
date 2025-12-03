package com.restaurant.service;

import com.restaurant.dto.response.AvailabilityResponse;
import com.restaurant.dto.response.RestaurantResponse;
import com.restaurant.exception.ResourceNotFoundException;
import com.restaurant.exception.ValidationException;
import com.restaurant.model.Restaurant;
import com.restaurant.model.RestaurantTable;
import com.restaurant.repository.RestaurantRepository;
import com.restaurant.repository.TableRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RestaurantService {
    
    private final RestaurantRepository restaurantRepository;
    private final TableRepository tableRepository;
    
    public RestaurantService(RestaurantRepository restaurantRepository, 
                            TableRepository tableRepository) {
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
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant", id));
        return convertToResponse(restaurant);
    }
    
    public List<RestaurantResponse> getRestaurantsByCity(String city) {
        // Simple implementation - you might want to add city field to Restaurant
        return restaurantRepository.findAll().stream()
                .filter(r -> r.getAddress().toLowerCase().contains(city.toLowerCase()))
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
    
    public AvailabilityResponse checkAvailability(Long restaurantId, 
                                                 LocalDateTime dateTime, 
                                                 Integer guests) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant", restaurantId));
        
        // Check if within opening hours
        LocalTime reservationTime = dateTime.toLocalTime();
        if (reservationTime.isBefore(restaurant.getOpeningTime()) || 
            reservationTime.isAfter(restaurant.getClosingTime())) {
            throw new ValidationException("Reservation time is outside restaurant opening hours");
        }
        
        // Calculate time slot (2-hour slot)
        LocalDateTime slotStart = dateTime.withMinute(0).withSecond(0).withNano(0);
        LocalDateTime slotEnd = slotStart.plusHours(2);
        
        // Find available tables
        List<RestaurantTable> availableTables = tableRepository.findAvailableTables(
                restaurantId, guests, slotStart, slotEnd);
        
        List<AvailabilityResponse.TableAvailability> tableAvailabilities = 
                availableTables.stream()
                        .map(table -> new AvailabilityResponse.TableAvailability(
                                table.getId(),
                                table.getTableNumber(),
                                table.getCapacity()
                        ))
                        .collect(Collectors.toList());
        
        return new AvailabilityResponse(
                restaurant.getId(),
                restaurant.getName(),
                dateTime,
                guests,
                tableAvailabilities
        );
    }
    
    private RestaurantResponse convertToResponse(Restaurant restaurant) {
        return new RestaurantResponse(
                restaurant.getId(),
                restaurant.getName(),
                restaurant.getAddress(),
                restaurant.getPhoneNumber(),
                restaurant.getOpeningTime(),
                restaurant.getClosingTime()
        );
    }
}