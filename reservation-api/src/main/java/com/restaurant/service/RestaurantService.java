package com.restaurant.service;

import com.restaurant.config.ReservationRules;
import com.restaurant.entity.DiningTable;
import com.restaurant.entity.Reservation;
import com.restaurant.entity.Restaurant;
import com.restaurant.enums.ReservationStatus;
import com.restaurant.exception.ResourceNotFoundException;
import com.restaurant.exception.ValidationException;
import com.restaurant.repository.DiningTableRepository;
import com.restaurant.repository.ReservationRepository;
import com.restaurant.repository.RestaurantRepository;
import com.restaurant.service.model.AvailabilitySlot;
import com.restaurant.service.util.TimeSlotUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;
    private final DiningTableRepository diningTableRepository;
    private final ReservationRepository reservationRepository;

    public RestaurantService(
            RestaurantRepository restaurantRepository,
            DiningTableRepository diningTableRepository,
            ReservationRepository reservationRepository
    ) {
        this.restaurantRepository = restaurantRepository;
        this.diningTableRepository = diningTableRepository;
        this.reservationRepository = reservationRepository;
    }

    public List<Restaurant> getAll() {
        return restaurantRepository.findAll();
    }

    public Restaurant getById(Long id) {
        return restaurantRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));
    }

    public Restaurant create(Restaurant restaurant) {
        return restaurantRepository.save(restaurant);
    }

    public List<DiningTable> getTables(Long restaurantId) {
        getById(restaurantId);
        return diningTableRepository.findByRestaurantId(restaurantId);
    }

    public List<AvailabilitySlot> getAvailability(Long restaurantId, LocalDate date, int partySize) {
        if (date == null) {
            throw new ValidationException("Reservation date is required");
        }
        Restaurant restaurant = getById(restaurantId);
        List<DiningTable> tables = eligibleTables(restaurantId, normalizePartySize(partySize));
        if (tables.isEmpty()) {
            return List.of();
        }
        List<Reservation> reservations = reservationRepository
                .findByReservationDateAndTableIn(date, tables);
        return buildSlots(restaurant, tables, reservations);
    }

    private List<DiningTable> eligibleTables(Long restaurantId, int partySize) {
        return diningTableRepository
                .findByRestaurantIdAndCapacityGreaterThanEqual(restaurantId, partySize);
    }

    private int normalizePartySize(int partySize) {
        if (partySize < 1) {
            throw new ValidationException("Party size must be at least 1");
        }
        return partySize;
    }

    private List<AvailabilitySlot> buildSlots(
            Restaurant restaurant,
            List<DiningTable> tables,
            List<Reservation> reservations
    ) {
        Map<Long, List<Reservation>> reservationMap = groupByTable(reservations);
        List<AvailabilitySlot> slots = new ArrayList<>();
        for (LocalTime slotStart : slotStartTimes(restaurant)) {
            LocalTime slotEnd = slotStart.plusMinutes(ReservationRules.RESERVATION_DURATION_MINUTES);
            List<Long> freeTables = collectFreeTables(tables, reservationMap, slotStart, slotEnd);
            if (!freeTables.isEmpty()) {
                slots.add(new AvailabilitySlot(slotStart, slotEnd, freeTables));
            }
        }
        return slots;
    }

    private Map<Long, List<Reservation>> groupByTable(List<Reservation> reservations) {
        return reservations
                .stream()
                .collect(Collectors.groupingBy(reservation -> reservation.getTable().getId()));
    }

    private List<Long> collectFreeTables(
            List<DiningTable> tables,
            Map<Long, List<Reservation>> reservationsByTable,
            LocalTime slotStart,
            LocalTime slotEnd
    ) {
        return tables
                .stream()
                .filter(table -> isTableFree(
                        reservationsByTable.getOrDefault(table.getId(), List.of()),
                        slotStart,
                        slotEnd
                ))
                .map(DiningTable::getId)
                .toList();
    }

    private boolean isTableFree(
            List<Reservation> reservations,
            LocalTime slotStart,
            LocalTime slotEnd
    ) {
        return reservations
                .stream()
                .filter(reservation -> reservation.getStatus() != ReservationStatus.CANCELLED)
                .noneMatch(reservation -> TimeSlotUtils.overlaps(
                        slotStart,
                        slotEnd,
                        reservation.getStartTime(),
                        reservation.getStartTime().plusMinutes(reservation.getDurationMinutes())
                ));
    }

    private List<LocalTime> slotStartTimes(Restaurant restaurant) {
        List<LocalTime> slots = new ArrayList<>();
        LocalTime cursor = restaurant.getOpeningTime();
        LocalTime closing = restaurant.getClosingTime();
        while (!cursor.plusMinutes(ReservationRules.RESERVATION_DURATION_MINUTES).isAfter(closing)) {
            slots.add(cursor);
            cursor = cursor.plusMinutes(ReservationRules.AVAILABILITY_STEP_MINUTES);
        }
        return slots;
    }
}


