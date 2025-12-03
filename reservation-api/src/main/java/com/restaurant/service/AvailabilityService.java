package com.restaurant.service;

import com.restaurant.dto.response.AvailabilityResponse;
import com.restaurant.entity.DiningTable;
import com.restaurant.entity.Reservation;
import com.restaurant.entity.Restaurant;
import com.restaurant.exception.ResourceNotFoundException;
import com.restaurant.repository.DiningTableRepository;
import com.restaurant.repository.ReservationRepository;
import com.restaurant.repository.RestaurantRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class AvailabilityService {

    private static final int SLOT_INTERVAL_MINUTES = 30;
    private static final int DINING_DURATION_MINUTES = 120;

    private final RestaurantRepository restaurantRepository;
    private final DiningTableRepository tableRepository;
    private final ReservationRepository reservationRepository;

    public AvailabilityService(RestaurantRepository restaurantRepository,
            DiningTableRepository tableRepository,
            ReservationRepository reservationRepository) {
        this.restaurantRepository = restaurantRepository;
        this.tableRepository = tableRepository;
        this.reservationRepository = reservationRepository;
    }

    public AvailabilityResponse checkAvailability(Long restaurantId, LocalDate date, int partySize) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));

        List<DiningTable> suitableTables = tableRepository.findByRestaurantId(restaurantId).stream()
                .filter(table -> table.getCapacity() >= partySize)
                .collect(Collectors.toList());

        if (suitableTables.isEmpty()) {
            return new AvailabilityResponse(restaurantId, date, List.of());
        }

        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.atTime(LocalTime.MAX);
        List<Reservation> todaysReservations = reservationRepository
                .findAllActiveReservationsForRestaurant(restaurantId, startOfDay, endOfDay);

        List<AvailabilityResponse.TimeSlot> timeSlots = new ArrayList<>();
        LocalTime currentTime = restaurant.getOpeningTime();

        while (!currentTime.plusMinutes(DINING_DURATION_MINUTES).isAfter(restaurant.getClosingTime())) {
            boolean isAvailable = isSlotAvailable(currentTime, suitableTables, todaysReservations, date);
            timeSlots.add(new AvailabilityResponse.TimeSlot(currentTime, isAvailable));

            currentTime = currentTime.plusMinutes(SLOT_INTERVAL_MINUTES);
        }

        return new AvailabilityResponse(restaurantId, date, timeSlots);
    }

    private boolean isSlotAvailable(LocalTime time, List<DiningTable> tables,
            List<Reservation> reservations, LocalDate date) {
        LocalDateTime checkTime = date.atTime(time);

        for (DiningTable table : tables) {
            boolean isTableBooked = reservations.stream()
                    .anyMatch(res -> res.getDiningTable().getId().equals(table.getId()) &&
                            isTimeOverlap(res.getReservationTime(), checkTime));

            if (!isTableBooked) {
                return true;
            }
        }
        return false;
    }

    private boolean isTimeOverlap(LocalDateTime existingTime, LocalDateTime checkTime) {

        return existingTime.isBefore(checkTime.plusMinutes(DINING_DURATION_MINUTES)) &&
                existingTime.plusMinutes(DINING_DURATION_MINUTES).isAfter(checkTime);
    }
}