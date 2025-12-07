package com.restaurant.service;

import com.restaurant.dto.response.*;
import com.restaurant.exception.NotFoundException;
import com.restaurant.model.DiningTable;
import com.restaurant.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RestaurantService {
        private final RestaurantRepository restaurantRepo;
        private final DiningTableRepository tableRepo;

        public List<RestaurantResponse> list() {
                return restaurantRepo.findAll().stream()
                                .map(r -> new RestaurantResponse(r.getId(), r.getName(), r.getAddress(), r.getPhone()))
                                .toList();
        }

        public RestaurantDetailResponse detail(Long id) {
                var r = restaurantRepo.findById(id).orElseThrow(() -> new NotFoundException("Restaurant not found"));
                var tables = r.getTables().stream()
                                .map(t -> new TableResponse(t.getId(), t.getTableNumber(), t.getSeats()))
                                .toList();
                return new RestaurantDetailResponse(r.getId(), r.getName(), tables);
        }

        public List<SlotAvailability> availability(Long restaurantId, LocalDate date) {
                restaurantRepo.findById(restaurantId).orElseThrow(() -> new NotFoundException("Restaurant not found"));
                return List.of(0, 1, 2, 3, 4).stream().map(slot -> {
                        LocalTime start = LocalTime.of(12 + slot * 2, 0);
                        List<DiningTable> free = tableRepo.findAvailable(restaurantId, date, slot);
                        var tables = free.stream()
                                        .map(t -> new TableResponse(t.getId(), t.getTableNumber(), t.getSeats()))
                                        .toList();
                        return new SlotAvailability(slot, start, start.plusHours(2), tables);
                }).toList();
        }
}