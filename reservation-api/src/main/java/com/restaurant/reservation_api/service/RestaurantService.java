// service/RestaurantService.java
package com.restaurant.service;

import com.restaurant.dto.response.*;
import com.restaurant.exception.NotFoundException;
import com.restaurant.model.DiningTable;
import com.restaurant.model.Restaurant;
import com.restaurant.repository.DiningTableRepository;
import com.restaurant.repository.RestaurantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RestaurantService {
    private final RestaurantRepository restaurantRepository;
    private final DiningTableRepository tableRepository;

    public List<RestaurantResponse> getAllRestaurants() {
        return restaurantRepository.findAll().stream()
                .map(r -> RestaurantResponse.builder()
                        .id(r.getId()).name(r.getName())
                        .address(r.getAddress()).phone(r.getPhone())
                        .build())
                .toList();
    }

    public RestaurantDetailResponse getRestaurantDetail(Long id) {
        Restaurant r = restaurantRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("餐厅不存在"));

        List<TableResponse> tables = r.getTables().stream()
                .map(t -> TableResponse.builder()
                        .id(t.getId())
                        .tableNumber(t.getTableNumber())
                        .seats(t.getSeats())
                        .build())
                .toList();

        return RestaurantDetailResponse.builder()
                .id(r.getId()).name(r.getName())
                .address(r.getAddress()).tables(tables)
                .build();
    }

    public List<SlotAvailability> getAvailability(Long restaurantId, LocalDate date) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new NotFoundException("餐厅不存在"));

        return List.of(0, 1, 2, 3, 4).stream().map(slot -> {
            LocalTime start = LocalTime.of(12 + slot * 2, 0);
            List<DiningTable> available = tableRepository
                    .findAvailableTables(restaurantId, date, slot);
            List<TableResponse> tables = available.stream()
                    .map(t -> TableResponse.builder()
                            .id(t.getId()).tableNumber(t.getTableNumber())
                            .seats(t.getSeats()).build())
                    .toList();
            return SlotAvailability.builder()
                    .slot(slot)
                    .startTime(start)
                    .endTime(start.plusHours(2))
                    .availableTables(tables)
                    .build();
        }).toList();
    }
}