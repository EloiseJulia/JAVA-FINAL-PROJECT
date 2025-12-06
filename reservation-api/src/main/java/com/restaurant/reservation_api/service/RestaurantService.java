package com.restaurant.reservation_api.service;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.restaurant.reservation_api.dto.response.AvailabilityResponse;
import com.restaurant.reservation_api.dto.response.RestaurantResponse;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.model.ReservationStatus;
import com.restaurant.reservation_api.model.Restaurant;
import com.restaurant.reservation_api.model.RestaurantTable;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.repository.RestaurantRepository;
import com.restaurant.reservation_api.repository.RestaurantTableRepository;

@Service
public class RestaurantService {
    
    @Autowired
    private RestaurantRepository restaurantRepository;
    
    @Autowired
    private RestaurantTableRepository tableRepository;
    
    @Autowired
    private ReservationRepository reservationRepository;
    
    public List<RestaurantResponse> getAllRestaurants() {
        return restaurantRepository.findAll().stream()
            .map(this::toResponse)
            .collect(Collectors.toList());
    }
    
    public RestaurantResponse getRestaurantById(Long id) {
        Restaurant restaurant = restaurantRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Restaurant", id));
        return toResponse(restaurant);
    }
    
    public AvailabilityResponse checkAvailability(Long restaurantId, LocalDate date) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
            .orElseThrow(() -> new ResourceNotFoundException("Restaurant", restaurantId));
        
        // Get all tables for this restaurant
        List<RestaurantTable> allTables = tableRepository.findByRestaurantId(restaurantId);
        
        // Get booked table IDs for this date and restaurant (only check PENDING and CONFIRMED statuses)
        // Note: This only checks the date, not specific time, as availability queries are typically
        // used to see which tables are available on a given day
        // Time-specific checks should be done when creating a reservation
        List<ReservationStatus> activeStatuses = Arrays.asList(
            ReservationStatus.PENDING,
            ReservationStatus.CONFIRMED
        );
        
        List<Long> bookedTableIds = reservationRepository.findByReservationDateAndRestaurantId(date, restaurantId)
            .stream()
            .filter(r -> activeStatuses.contains(r.getStatus())) // Only consider active reservations
            .map(r -> r.getTable().getId())
            .distinct()
            .collect(Collectors.toList());
        
        // Filter out available tables
        List<AvailabilityResponse.AvailableTable> availableTables = allTables.stream()
            .filter(table -> !bookedTableIds.contains(table.getId()))
            .map(this::toAvailableTable)
            .collect(Collectors.toList());
        
        AvailabilityResponse response = new AvailabilityResponse();
        response.setRestaurantId(restaurant.getId());
        response.setRestaurantName(restaurant.getName());
        response.setDate(date.toString());
        response.setAvailableTables(availableTables);
        
        return response;
    }
    
    private RestaurantResponse toResponse(Restaurant restaurant) {
        RestaurantResponse response = new RestaurantResponse();
        response.setId(restaurant.getId());
        response.setName(restaurant.getName());
        response.setAddress(restaurant.getAddress());
        response.setPhone(restaurant.getPhone());
        response.setOpeningTime(restaurant.getOpeningTime());
        response.setClosingTime(restaurant.getClosingTime());
        
        // Convert table list
        List<RestaurantResponse.TableInfo> tableInfos = restaurant.getTables().stream()
            .map(this::toTableInfo)
            .collect(Collectors.toList());
        response.setTables(tableInfos);
        
        return response;
    }
    
    private RestaurantResponse.TableInfo toTableInfo(RestaurantTable table) {
        RestaurantResponse.TableInfo info = new RestaurantResponse.TableInfo();
        info.setId(table.getId());
        info.setTableNumber(table.getTableNumber());
        info.setCapacity(table.getCapacity());
        info.setTableType(table.getTableType().name());
        return info;
    }
    
    private AvailabilityResponse.AvailableTable toAvailableTable(RestaurantTable table) {
        AvailabilityResponse.AvailableTable available = new AvailabilityResponse.AvailableTable();
        available.setTableId(table.getId());
        available.setTableNumber(table.getTableNumber());
        available.setCapacity(table.getCapacity());
        available.setTableType(table.getTableType().name());
        return available;
    }
}

