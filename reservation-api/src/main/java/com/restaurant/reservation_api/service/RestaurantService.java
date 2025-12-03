// src/main/java/com/restaurant/reservation_api/service/RestaurantService.java
package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.AvailabilityDTO;
import com.restaurant.reservation_api.dto.RestaurantDTO;
import com.restaurant.reservation_api.dto.TableDTO;
import com.restaurant.reservation_api.entity.Restaurant;
import com.restaurant.reservation_api.entity.TableEntity;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.repository.RestaurantRepository;
import com.restaurant.reservation_api.repository.TableRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for restaurant management.
 */
@Service
@RequiredArgsConstructor
public class RestaurantService {
    private final RestaurantRepository restaurantRepository;
    private final TableRepository tableRepository;
    private final ReservationService reservationService;

    public List<RestaurantDTO> getAllRestaurants() {
        return restaurantRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public RestaurantDTO getRestaurantById(Long id) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));
        return mapToDTO(restaurant);
    }

    public AvailabilityDTO getAvailability(Long restaurantId, LocalDate date) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));

        List<TableDTO> availableTables = restaurant.getTables().stream()
                .filter(table -> isTableAvailableForDay(table, date))
                .map(this::mapTableToDTO)
                .collect(Collectors.toList());

        return new AvailabilityDTO(availableTables);
    }

    private boolean isTableAvailableForDay(TableEntity table, LocalDate date) {
        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.plusDays(1).atStartOfDay();
        return reservationService.findOverlappingReservations(table.getId(), start, end).isEmpty();
    }

    private RestaurantDTO mapToDTO(Restaurant restaurant) {
        List<TableDTO> tableDTOS = restaurant.getTables().stream()
                .map(this::mapTableToDTO)
                .collect(Collectors.toList());
        return new RestaurantDTO(restaurant.getId(), restaurant.getName(), restaurant.getAddress(),
                restaurant.getOpeningTime(), restaurant.getClosingTime(), tableDTOS);
    }

    private TableDTO mapTableToDTO(TableEntity table) {
        return new TableDTO(table.getId(), table.getCapacity(), table.getTableNumber());
    }
}