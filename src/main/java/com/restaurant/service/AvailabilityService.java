package com.restaurant.service;

import com.restaurant.model.Restaurant;
import com.restaurant.repository.ReservationRepository;
import com.restaurant.repository.RestaurantRepository;
import com.restaurant.repository.TableRepository;
import org.springframework.stereotype.Service;

import java.time.*;
import java.util.ArrayList;
import java.util.List;

@Service
public class AvailabilityService {

    private final ReservationRepository reservationRepository;
    private final TableRepository tableRepository;
    private final RestaurantRepository restaurantRepository;

    public AvailabilityService(ReservationRepository reservationRepository,
            TableRepository tableRepository,
            RestaurantRepository restaurantRepository) {
        this.reservationRepository = reservationRepository;
        this.tableRepository = tableRepository;
        this.restaurantRepository = restaurantRepository;
    }

    public boolean isTableAvailable(Long tableId, LocalDateTime startTime, int durationMinutes) {
        LocalDateTime endTime = startTime.plusMinutes(durationMinutes);
        List<com.restaurant.model.Reservation> conflicts = reservationRepository.findByTableIdAndDateTimeBetween(
                tableId,
                startTime.minusMinutes(durationMinutes),
                endTime.plusMinutes(durationMinutes));
        return conflicts.isEmpty();
    }

    public List<LocalDateTime> getAvailableSlots(Long restaurantId, LocalDate date) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new IllegalArgumentException("Restaurant not found"));

        LocalTime open = restaurant.getOpeningTime();
        LocalTime close = restaurant.getClosingTime();

        List<LocalDateTime> slots = new ArrayList<>();
        LocalDateTime start = LocalDateTime.of(date, open);
        LocalDateTime end = LocalDateTime.of(date, close);

        for (LocalDateTime slot = start; slot.plusHours(2).isBefore(end.plusMinutes(1)); slot = slot.plusHours(2)) {

            final LocalDateTime currentSlot = slot; // 解决 lambda 引用问题
            boolean anyTableAvailable = tableRepository.findByRestaurantId(restaurantId).stream()
                    .anyMatch(table -> isTableAvailable(table.getId(), currentSlot, 120));
            if (anyTableAvailable) {
                slots.add(slot);
            }
        }
        return slots;
    }
}