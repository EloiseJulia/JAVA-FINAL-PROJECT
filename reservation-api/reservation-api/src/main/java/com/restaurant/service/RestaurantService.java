package com.restaurant.service;

import java.time.LocalTime;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.restaurant.dto.request.AvailabilityRequest;
import com.restaurant.dto.request.CreateRestaurantRequest;
import com.restaurant.dto.request.UpdateRestaurantRequest;
import com.restaurant.dto.response.AvailabilityResponse;
import com.restaurant.exception.InvalidReservationException;
import com.restaurant.exception.RestaurantNotFoundException;
import com.restaurant.model.RestaurantTable;
import com.restaurant.model.Reservation;
import com.restaurant.model.restaurant.Restaurant;
import com.restaurant.repository.RestaurantRepository;
import com.restaurant.repository.TableRepository;
import com.restaurant.repository.ReservationRepository;

import jakarta.transaction.Transactional;

@Service
@Transactional
public class RestaurantService {

    @Autowired
    private RestaurantRepository restaurantRepository;

    @Autowired
    private TableRepository tableRepository;

    @Autowired
    private ReservationRepository reservationRepository;

    public List<Restaurant> getAllRestaurants() {
        return restaurantRepository.findAll();
    }

    public Restaurant getRestaurantById(Long id) {
        return restaurantRepository.findById(id)
                .orElseThrow(() -> new RestaurantNotFoundException());
    }

    public Restaurant createRestaurant(CreateRestaurantRequest request) {
        // Validate that a restaurant with the same name doesn't already exist
        if (restaurantRepository.findByName(request.getName()).isPresent()) {
            throw new InvalidReservationException("Restaurant with name " + request.getName() + " already exists");
        }

        // Parse times
        LocalTime openingTime = LocalTime.parse(request.getOpeningTime());
        LocalTime closingTime = LocalTime.parse(request.getClosingTime());

        // Create restaurant
        Restaurant restaurant = new Restaurant(
                request.getName(),
                request.getAddress(),
                request.getPhone(),
                openingTime,
                closingTime);

        return restaurantRepository.save(restaurant);
    }

    public Restaurant updateRestaurant(Long id, UpdateRestaurantRequest request) {
        Restaurant restaurant = getRestaurantById(id);

        // Update fields if provided
        if (request.getName() != null && !request.getName().isEmpty()) {
            restaurant.setName(request.getName());
        }

        if (request.getAddress() != null) {
            restaurant.setAddress(request.getAddress());
        }

        if (request.getPhone() != null) {
            restaurant.setPhone(request.getPhone());
        }

        if (request.getOpeningTime() != null && !request.getOpeningTime().isEmpty()) {
            restaurant.setOpeningTime(LocalTime.parse(request.getOpeningTime()));
        }

        if (request.getClosingTime() != null && !request.getClosingTime().isEmpty()) {
            restaurant.setClosingTime(LocalTime.parse(request.getClosingTime()));
        }

        return restaurantRepository.save(restaurant);
    }

    public void deleteRestaurant(Long id) {
        if (!restaurantRepository.existsById(id)) {
            throw new RestaurantNotFoundException();
        }
        restaurantRepository.deleteById(id);
    }

    public AvailabilityResponse checkAvailability(Long restaurantId, AvailabilityRequest request) {
        Restaurant restaurant = getRestaurantById(restaurantId);

        // Check if the restaurant is open during the requested time
        if (request.getStartTime().isBefore(restaurant.getOpeningTime()) ||
                request.getEndTime().isAfter(restaurant.getClosingTime())) {
            throw new InvalidReservationException("Requested time is outside restaurant operating hours");
        }

        // Check if the date is in the past
        if (request.getReservationDate().isBefore(LocalDate.now())) {
            throw new InvalidReservationException("Cannot book for past dates");
        }

        // Get all tables for this restaurant
        List<RestaurantTable> tables = tableRepository.findByRestaurantId(restaurantId);

        // Filter tables by capacity
        List<RestaurantTable> suitableTables = tables.stream()
                .filter(table -> table.getCapacity() >= request.getNumberOfGuests())
                .collect(Collectors.toList());

        // Check for conflicts with existing reservations
        List<RestaurantTable> availableTables = suitableTables.stream()
                .filter(table -> isTableAvailable(table.getId(), request.getReservationDate(),
                        request.getStartTime(), request.getEndTime()))
                .collect(Collectors.toList());

        AvailabilityResponse response = new AvailabilityResponse();
        response.setRestaurantId(restaurantId);
        response.setRestaurantName(restaurant.getName());
        response.setDate(request.getReservationDate());
        response.setStartTime(request.getStartTime());
        response.setEndTime(request.getEndTime());
        response.setNumberOfGuests(request.getNumberOfGuests());
        response.setIsAvailable(!availableTables.isEmpty());

        return response;
    }

    private boolean isTableAvailable(Long tableId, LocalDate date, LocalTime startTime, LocalTime endTime) {
        List<Reservation> reservations = reservationRepository.findByRestaurantTableIdAndReservationDate(tableId, date);

        for (Reservation reservation : reservations) {
            // Check for time overlap
            if (!(endTime.isBefore(reservation.getStartTime()) || startTime.isAfter(reservation.getEndTime()))) {
                return false; // There is a conflict
            }
        }

        return true; // No conflicts found
    }
}