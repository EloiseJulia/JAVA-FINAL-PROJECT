package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.constants.ReservationConstants;
import com.restaurant.reservation_api.dto.request.RestaurantRequest;
import com.restaurant.reservation_api.dto.response.AvailabilityResponse;
import com.restaurant.reservation_api.dto.response.RestaurantResponse;
import com.restaurant.reservation_api.dto.response.TableAvailabilityResponse;
import com.restaurant.reservation_api.dto.response.TableResponse;
import com.restaurant.reservation_api.dto.response.TimeSlotResponse;
import com.restaurant.reservation_api.model.Reservation;
import com.restaurant.reservation_api.model.ReservationStatus;
import com.restaurant.reservation_api.model.Restaurant;
import com.restaurant.reservation_api.model.Table;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.repository.RestaurantRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@Transactional
public class RestaurantService {
    private static final String RESTAURANT_NOT_FOUND = "Restaurant not found with id: %d";

    private final RestaurantRepository restaurantRepository;
    private final ReservationRepository reservationRepository;

    public RestaurantService(RestaurantRepository restaurantRepository,
            ReservationRepository reservationRepository) {
        this.restaurantRepository = restaurantRepository;
        this.reservationRepository = reservationRepository;
    }

    public RestaurantResponse createRestaurant(RestaurantRequest request) {
        Restaurant restaurant = mapToEntity(request);
        addTablesToRestaurant(restaurant, request);
        Objects.requireNonNull(restaurant, "Restaurant cannot be null");
        Restaurant savedRestaurant = restaurantRepository.save(restaurant);
        return mapToResponse(savedRestaurant);
    }

    @Transactional(readOnly = true)
    public List<RestaurantResponse> getAllRestaurants() {
        return restaurantRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public RestaurantResponse getRestaurantById(Long id) {
        Objects.requireNonNull(id, "Restaurant ID cannot be null");
        Restaurant restaurant = findRestaurantById(id);
        return mapToResponse(restaurant);
    }

    @Transactional(readOnly = true)
    public AvailabilityResponse checkAvailability(Long restaurantId, LocalDate date) {
        Objects.requireNonNull(restaurantId, "Restaurant ID cannot be null");
        Objects.requireNonNull(date, "Date cannot be null");
        Restaurant restaurant = findRestaurantById(restaurantId);
        List<Reservation> existingReservations = getActiveReservationsForDate(restaurantId, date);
        List<TableAvailabilityResponse> tableAvailabilities = calculateAvailableTables(restaurant, date,
                existingReservations);

        return new AvailabilityResponse(restaurant.getId(),
                restaurant.getName(),
                date,
                tableAvailabilities);
    }

    private Restaurant findRestaurantById(Long id) {
        Objects.requireNonNull(id, "Restaurant ID cannot be null");
        return restaurantRepository.findByIdWithTables(id)
                .orElseThrow(() -> new ResourceNotFoundException(String.format(RESTAURANT_NOT_FOUND, id)));
    }

    private List<Reservation> getActiveReservationsForDate(Long restaurantId, LocalDate date) {
        List<ReservationStatus> activeStatuses = List.of(
                ReservationStatus.PENDING,
                ReservationStatus.CONFIRMED);
        LocalDateTime dateStart = date.atStartOfDay();
        LocalDateTime dateEnd = date.plusDays(1).atStartOfDay();
        return reservationRepository.findByRestaurantIdAndDate(restaurantId, dateStart, dateEnd, activeStatuses);
    }

    private List<TableAvailabilityResponse> calculateAvailableTables(Restaurant restaurant, LocalDate date,
            List<Reservation> existingReservations) {
        List<TableAvailabilityResponse> tableAvailabilities = new ArrayList<>();
        LocalTime openingTime = restaurant.getOpeningTime();
        LocalTime closingTime = restaurant.getClosingTime();

        for (Table table : restaurant.getTables()) {
            TableAvailabilityResponse tableAvailability = createTableAvailabilityResponse(table, openingTime,
                    closingTime, date, existingReservations);
            // Only add table if it has available slots
            if (!tableAvailability.getAvailableSlots().isEmpty()) {
                tableAvailabilities.add(tableAvailability);
            }
        }
        return tableAvailabilities;
    }

    private TableAvailabilityResponse createTableAvailabilityResponse(Table table, LocalTime openingTime,
            LocalTime closingTime, LocalDate date, List<Reservation> existingReservations) {
        TableAvailabilityResponse tableAvailability = new TableAvailabilityResponse(table.getId(),
                table.getTableNumber(), table.getCapacity());
        List<LocalTime> timeSlots = generateTimeSlots(openingTime, closingTime);

        for (LocalTime slot : timeSlots) {
            if (isTableAvailableAtSlot(table, slot, date, existingReservations)) {
                LocalTime slotEnd = slot.plusHours(ReservationConstants.RESERVATION_DURATION_HOURS);
                TimeSlotResponse timeSlot = new TimeSlotResponse(slot, slotEnd);
                tableAvailability.getAvailableSlots().add(timeSlot);
            }
        }
        return tableAvailability;
    }

    private List<LocalTime> generateTimeSlots(LocalTime openingTime, LocalTime closingTime) {
        List<LocalTime> slots = new ArrayList<>();
        LocalTime current = openingTime;

        while (current.plusHours(ReservationConstants.RESERVATION_DURATION_HOURS).isBefore(closingTime)
                || current.plusHours(ReservationConstants.RESERVATION_DURATION_HOURS).equals(closingTime)) {
            slots.add(current);
            current = current.plusHours(1);

        }
        return slots;
    }

    private boolean isTableAvailableAtSlot(Table table, LocalTime slot, LocalDate date,
            List<Reservation> existingReservations) {
        LocalDateTime slotStart = LocalDateTime.of(date, slot);
        LocalDateTime slotEnd = slotStart.plusHours(ReservationConstants.RESERVATION_DURATION_HOURS);

        return existingReservations.stream()
                .noneMatch(reservation -> isReservationConflicting(reservation, table.getId(), slotStart, slotEnd));
    }

    private boolean isReservationConflicting(Reservation reservation, Long tableId, LocalDateTime slotStart,
            LocalDateTime slotEnd) {
        if (!reservation.getTable().getId().equals(tableId)) {
            return false;
        }
        LocalDateTime reservationStart = reservation.getReservationDateTime();
        LocalDateTime reservationEnd = reservationStart.plusHours(ReservationConstants.RESERVATION_DURATION_HOURS);

        return reservationStart.isBefore(slotEnd) && reservationEnd.isAfter(slotStart);
    }

    private Restaurant mapToEntity(RestaurantRequest request) {
        return new Restaurant(
                request.getName(),
                request.getAddress(),
                request.getPhoneNumber(),
                request.getOpeningTime(),
                request.getClosingTime());
    }

    private void addTablesToRestaurant(Restaurant restaurant, RestaurantRequest request) {
        if (request.getTables() != null && !request.getTables().isEmpty()) {
            for (com.restaurant.reservation_api.dto.request.TableRequest tableRequest : request.getTables()) {
                Table table = new Table(
                        tableRequest.getTableNumber(),
                        tableRequest.getCapacity(),
                        restaurant);
                restaurant.getTables().add(table);
            }
        }
    }

    private RestaurantResponse mapToResponse(Restaurant restaurant) {
        List<TableResponse> tableResponses = restaurant.getTables().stream()
                .map(table -> new TableResponse(
                        table.getId(),
                        table.getTableNumber(),
                        table.getCapacity(),
                        restaurant.getId()))
                .collect(Collectors.toList());

        return new RestaurantResponse(
                restaurant.getId(),
                restaurant.getName(),
                restaurant.getAddress(),
                restaurant.getPhoneNumber(),
                restaurant.getOpeningTime(),
                restaurant.getClosingTime(),
                tableResponses);
    }

}
