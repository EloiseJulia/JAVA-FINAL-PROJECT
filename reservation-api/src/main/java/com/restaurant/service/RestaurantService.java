package com.restaurant.service;

import com.restaurant.dto.response.AvailabilityResponse;
import com.restaurant.dto.response.RestaurantResponse;
import com.restaurant.dto.response.TableResponse;
import com.restaurant.exception.ResourceNotFoundException;
import com.restaurant.exception.ValidationException;
import com.restaurant.model.Reservation;
import com.restaurant.model.ReservationStatus;
import com.restaurant.model.Restaurant;
import com.restaurant.model.RestaurantTable;
import com.restaurant.repository.ReservationRepository;
import com.restaurant.repository.RestaurantRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class RestaurantService {

    private static final int TIME_SLOT_DURATION_HOURS = 2;
    
    private final RestaurantRepository restaurantRepository;
    private final ReservationRepository reservationRepository;

    public RestaurantService(RestaurantRepository restaurantRepository,
                             ReservationRepository reservationRepository) {
        this.restaurantRepository = restaurantRepository;
        this.reservationRepository = reservationRepository;
    }

    public List<RestaurantResponse> findAll() {
        return restaurantRepository.findAll().stream()
                .map(RestaurantResponse::fromEntity)
                .toList();
    }

    public RestaurantResponse findById(Long id) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant", id));
        return RestaurantResponse.fromEntity(restaurant);
    }

    public Restaurant getRestaurantEntity(Long id) {
        return restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant", id));
    }

    public AvailabilityResponse getAvailability(Long restaurantId, LocalDate date) {
        if (date.isBefore(LocalDate.now())) {
            throw new ValidationException("Cannot check availability for past dates");
        }

        Restaurant restaurant = getRestaurantEntity(restaurantId);
        List<LocalTime> timeSlots = generateTimeSlots(restaurant);
        
        List<ReservationStatus> activeStatuses = Arrays.asList(
                ReservationStatus.PENDING, ReservationStatus.CONFIRMED);
        List<Reservation> existingReservations = reservationRepository
                .findByRestaurantAndDate(restaurantId, date, activeStatuses);

        List<AvailabilityResponse.TimeSlotAvailability> slotAvailabilities = new ArrayList<>();

        for (LocalTime slot : timeSlots) {
            Set<Long> bookedTableIds = existingReservations.stream()
                    .filter(r -> r.getTimeSlot().equals(slot))
                    .map(r -> r.getTable().getId())
                    .collect(Collectors.toSet());

            List<TableResponse> availableTables = restaurant.getTables().stream()
                    .filter(t -> !bookedTableIds.contains(t.getId()))
                    .map(TableResponse::fromEntity)
                    .toList();

            if (!availableTables.isEmpty()) {
                slotAvailabilities.add(new AvailabilityResponse.TimeSlotAvailability(
                        slot, availableTables));
            }
        }

        return new AvailabilityResponse(
                restaurant.getId(),
                restaurant.getName(),
                date,
                slotAvailabilities
        );
    }

    private List<LocalTime> generateTimeSlots(Restaurant restaurant) {
        List<LocalTime> slots = new ArrayList<>();
        LocalTime current = restaurant.getOpeningTime();
        LocalTime lastSlot = restaurant.getClosingTime().minusHours(TIME_SLOT_DURATION_HOURS);

        while (!current.isAfter(lastSlot)) {
            slots.add(current);
            current = current.plusHours(TIME_SLOT_DURATION_HOURS);
        }
        return slots;
    }
}
