package com.restaurant.reservationapi.service;

import com.restaurant.reservationapi.dto.request.CreateRestaurantRequest;
import com.restaurant.reservationapi.dto.request.CreateTableRequest; // Newly added
import com.restaurant.reservationapi.dto.response.*;
import com.restaurant.reservationapi.exception.ResourceNotFoundException;
import com.restaurant.reservationapi.model.*;
import com.restaurant.reservationapi.repository.*;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;
    private final RestaurantTableRepository restaurantTableRepository; // Newly added for injection
    private final ReservationRepository reservationRepository;
    private final DtoMapper mapper;

    public RestaurantService(RestaurantRepository restaurantRepository,
            RestaurantTableRepository restaurantTableRepository, // Newly added parameter
            ReservationRepository reservationRepository,
            DtoMapper mapper) {
        this.restaurantRepository = restaurantRepository;
        this.restaurantTableRepository = restaurantTableRepository; // Assign the injected bean
        this.reservationRepository = reservationRepository;
        this.mapper = mapper;
    }

    public RestaurantResponse createRestaurant(CreateRestaurantRequest request) {
        Restaurant restaurant = mapper.toRestaurant(request);
        Restaurant saved = restaurantRepository.save(restaurant);
        return mapper.toRestaurantResponse(saved);
    }

    // --- Newly added: Table creation logic ---
    public TableSummaryResponse createTable(Long restaurantId, CreateTableRequest request) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found: " + restaurantId));

        RestaurantTable table = mapper.toRestaurantTable(request);
        table.setRestaurant(restaurant); // Associate the table with the restaurant

        RestaurantTable savedTable = restaurantTableRepository.save(table);
        return mapper.toTableSummaryResponse(savedTable);
    }

    public List<RestaurantResponse> findAllRestaurants() {
        return restaurantRepository.findAll().stream().map(mapper::toRestaurantResponse).collect(Collectors.toList());
    }

    public RestaurantResponse findRestaurantById(Long id) {
        Restaurant r = restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found: " + id));
        return mapper.toRestaurantResponse(r);
    }

    public List<TableAvailabilityResponse> checkAvailability(Long restaurantId, LocalDate date) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found: " + restaurantId));

        List<RestaurantTable> tables = restaurant.getTables();
        List<TableAvailabilityResponse> results = new ArrayList<>();
        LocalTime current = restaurant.getOpeningTime();

        // Iterate through 2-hour time slots during restaurant opening hours
        while (current.isBefore(restaurant.getClosingTime())) {
            LocalDateTime start = date.atTime(current);
            LocalDateTime end = start.plusHours(2);
            // Filter tables that are not reserved for the current time slot
            List<RestaurantTable> available = tables.stream()
                    .filter(t -> isTableFree(t.getId(), start, end))
                    .collect(Collectors.toList());
            results.add(mapper.toTableAvailabilityResponse(start, available));
            current = current.plusHours(2);
        }
        return results;
    }

    // Check if the table has no conflicting reservations in the specified time
    // range
    private boolean isTableFree(Long tableId, LocalDateTime start, LocalDateTime end) {
        List<Reservation> conflicts = reservationRepository.findConflictingReservations(tableId, start, end);
        return conflicts.isEmpty();
    }
}