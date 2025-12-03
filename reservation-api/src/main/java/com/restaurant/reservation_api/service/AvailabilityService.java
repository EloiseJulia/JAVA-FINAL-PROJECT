package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.response.AvailabilityResponse;
import com.restaurant.reservation_api.dto.response.AvailableTimeSlotResponse;
import com.restaurant.reservation_api.dto.response.TableResponse;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.model.Reservation;
import com.restaurant.reservation_api.model.ReservationStatus;
import com.restaurant.reservation_api.model.Restaurant;
import com.restaurant.reservation_api.model.Table;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.repository.RestaurantRepository;
import com.restaurant.reservation_api.repository.TableRepository;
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

    private static final int SLOT_HOURS = 2;
    private static final List<ReservationStatus> ACTIVE_STATUSES = List.of(
        ReservationStatus.PENDING,
        ReservationStatus.CONFIRMED
    );

    private final RestaurantRepository restaurantRepository;
    private final TableRepository tableRepository;
    private final ReservationRepository reservationRepository;

    public AvailabilityService(
        RestaurantRepository restaurantRepository,
        TableRepository tableRepository,
        ReservationRepository reservationRepository
    ) {
        this.restaurantRepository = restaurantRepository;
        this.tableRepository = tableRepository;
        this.reservationRepository = reservationRepository;
    }

    public AvailabilityResponse getAvailability(Long restaurantId, LocalDate date) {
        Restaurant restaurant = findRestaurantById(restaurantId);
        List<Table> tables = tableRepository.findByRestaurantId(restaurantId);
        List<AvailableTimeSlotResponse> timeSlots = buildAvailableTimeSlots(restaurant, tables, date);
        return new AvailabilityResponse(
            restaurant.getId(),
            restaurant.getName(),
            date,
            timeSlots
        );
    }

    private Restaurant findRestaurantById(Long id) {
        return restaurantRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with id: " + id));
    }

    private List<AvailableTimeSlotResponse> buildAvailableTimeSlots(
        Restaurant restaurant,
        List<Table> tables,
        LocalDate date
    ) {
        List<AvailableTimeSlotResponse> slots = new ArrayList<>();
        LocalTime openingTime = restaurant.getOpeningTime();
        LocalTime closingTime = restaurant.getClosingTime();
        LocalTime currentStart = openingTime;
        LocalTime latestStart = closingTime.minusHours(SLOT_HOURS);
        while (!currentStart.isAfter(latestStart)) {
            LocalDateTime slotStart = LocalDateTime.of(date, currentStart);
            LocalDateTime slotEnd = slotStart.plusHours(SLOT_HOURS);
            List<TableResponse> availableTables = findAvailableTablesForSlot(tables, slotStart, slotEnd);
            if (!availableTables.isEmpty()) {
                slots.add(new AvailableTimeSlotResponse(slotStart, availableTables));
            }
            currentStart = currentStart.plusHours(SLOT_HOURS);
        }
        return slots;
    }

    private List<TableResponse> findAvailableTablesForSlot(
        List<Table> tables,
        LocalDateTime slotStart,
        LocalDateTime slotEnd
    ) {
        return tables.stream()
            .filter(table -> isTableAvailable(table, slotStart, slotEnd))
            .map(this::mapToTableResponse)
            .collect(Collectors.toList());
    }

    private boolean isTableAvailable(Table table, LocalDateTime slotStart, LocalDateTime slotEnd) {
        List<Reservation> reservations = reservationRepository.findOverlappingReservations(
            table.getId(),
            slotStart,
            slotEnd,
            ACTIVE_STATUSES
        );
        return reservations.isEmpty();
    }

    private TableResponse mapToTableResponse(Table table) {
        return new TableResponse(
            table.getId(),
            table.getTableNumber(),
            table.getCapacity(),
            table.getRestaurant().getId()
        );
    }
}


