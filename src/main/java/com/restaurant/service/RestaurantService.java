package com.restaurant.service;

import com.restaurant.dto.*;
import com.restaurant.model.*;
import com.restaurant.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;
    private final TableRepository tableRepository;
    private final ReviewService reviewService;

    public List<RestaurantResponse> getAllRestaurants() {
        List<Restaurant> restaurants = restaurantRepository.findAll();
        return restaurants.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    public RestaurantResponse getRestaurantById(Long id) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Restaurant not found"));
        return convertToResponse(restaurant);
    }



    public List<TableResponse> getRestaurantTables(Long restaurantId) {
        List<RestaurantTable> tables = tableRepository.findByRestaurantId(restaurantId);
        return tables.stream()
                .map(this::convertTableToResponse)
                .collect(Collectors.toList());
    }


    public List<TimeSlotResponse> checkAvailability(Long restaurantId, LocalDate date, int guests) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new RuntimeException("Restaurant not found"));

        List<RestaurantTable> tables = tableRepository.findByRestaurantId(restaurantId);
        LocalTime openTime = LocalTime.parse(restaurant.getOpenTime());
        LocalTime closeTime = LocalTime.parse(restaurant.getCloseTime());

        List<TimeSlotResponse> availableSlots = new ArrayList<>();
        LocalTime currentTime = openTime;

        while (currentTime.isBefore(closeTime)) {
            int availableTables = 0;
            for (RestaurantTable table : tables) {
                if (table.getCapacity() >= guests) {
                    // 检查是否已被预订（简化检查）
                    availableTables++;
                }
            }

            if (availableTables > 0) {
                TimeSlotResponse slot = new TimeSlotResponse();
                slot.setTime(currentTime.format(DateTimeFormatter.ofPattern("HH:mm")));
                slot.setAvailableTables(availableTables);
                slot.setAvailableForGuests(guests);
                availableSlots.add(slot);
            }

            currentTime = currentTime.plusHours(1);
        }

        return availableSlots;
    }

    private RestaurantResponse convertToResponse(Restaurant restaurant) {
        RestaurantResponse response = new RestaurantResponse();
        response.setId(restaurant.getId());
        response.setName(restaurant.getName());
        response.setAddress(restaurant.getAddress());
        response.setPhone(restaurant.getPhone());
        response.setOpenTime(restaurant.getOpenTime());
        response.setCloseTime(restaurant.getCloseTime());
        response.setTableCount(restaurant.getTables() != null ? restaurant.getTables().size() : 0);
        response.setAverageRating(reviewService.calculateAverageRating(restaurant.getId()));
        response.setReviewCount(reviewService.getReviewCount(restaurant.getId()));
        return response;
    }

    private TableResponse convertTableToResponse(RestaurantTable table) {
        TableResponse response = new TableResponse();
        response.setId(table.getId());
        response.setTableNumber(table.getTableNumber());
        response.setCapacity(table.getCapacity());
        response.setRestaurantName(table.getRestaurant().getName());
        return response;
    }
}