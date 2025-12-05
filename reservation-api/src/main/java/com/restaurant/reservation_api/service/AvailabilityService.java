package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.CheckAvailabilityRequest;
import com.restaurant.reservation_api.dto.request.TableSuggestionRequest;
import com.restaurant.reservation_api.dto.request.TimeSlotRequest;
import com.restaurant.reservation_api.dto.response.AvailabilityResponse;
import com.restaurant.reservation_api.dto.response.TableSuggestionResponse;
import com.restaurant.reservation_api.dto.response.TimeSlotResponse;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.model.Restaurant;
import com.restaurant.reservation_api.model.RestaurantTable;
import com.restaurant.reservation_api.repository.RestaurantRepository;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.repository.TableRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class AvailabilityService {

    private final RestaurantRepository restaurantRepository;
    private final TableRepository tableRepository;
    private final ReservationRepository reservationRepository;

    private static final int SLOT_DURATION_MINUTES = 120;
    private static final int SLOT_INTERVAL_MINUTES = 30;
    private static final int MAX_DAYS_IN_ADVANCE = 90;
    private static final int MAX_SUGGESTIONS = 5;

    public AvailabilityResponse checkAvailability(Long restaurantId, CheckAvailabilityRequest request) {
        // 修改：验证餐厅存在但不保存到未使用的变量
        findRestaurantById(restaurantId);
        validateRequestDate(request.date());

        List<RestaurantTable> suitableTables = tableRepository
                .findAvailableTablesByRestaurantAndCapacity(restaurantId, request.numberOfGuests());

        List<RestaurantTable> availableTables = suitableTables.stream()
                .filter(table -> isTableAvailable(table, request.date(), request.time()))
                .collect(Collectors.toList());

        boolean isAvailable = !availableTables.isEmpty();
        String message = isAvailable ? "Tables available for booking" : "No tables available for the requested time";

        List<com.restaurant.reservation_api.dto.response.TableResponse> tableResponses = availableTables.stream()
                .map(this::mapToTableResponse)
                .collect(Collectors.toList());

        return new AvailabilityResponse(isAvailable, tableResponses, message);
    }

    public List<TimeSlotResponse> getSmartTimeSuggestions(Long restaurantId, TimeSlotRequest request) {
        Restaurant restaurant = findRestaurantById(restaurantId);
        validateRequestDate(request.date());

        List<RestaurantTable> suitableTables = tableRepository
                .findAvailableTablesByRestaurantAndCapacity(restaurantId, request.numberOfGuests());

        if (suitableTables.isEmpty()) {
            return new ArrayList<>();
        }

        List<LocalTime> allSlots = generateTimeSlots(
                restaurant.getOpeningTime(),
                restaurant.getClosingTime());

        Map<LocalTime, Integer> slotAvailability = new LinkedHashMap<>();

        for (LocalTime slot : allSlots) {
            int availableTables = countAvailableTables(suitableTables, request.date(), slot);
            slotAvailability.put(slot, availableTables);
        }

        List<LocalTime> sortedSlots = slotAvailability.entrySet().stream()
                .sorted(Comparator.comparing((Map.Entry<LocalTime, Integer> e) -> e.getValue()).reversed()
                        .thenComparing(e -> calculateTimeScore(e.getKey())))
                .limit(MAX_SUGGESTIONS)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());

        return sortedSlots.stream()
                .map(slot -> new TimeSlotResponse(
                        slot,
                        slot.plusMinutes(SLOT_DURATION_MINUTES),
                        slotAvailability.get(slot),
                        getSlotAvailabilityStatus(slotAvailability.get(slot))))
                .collect(Collectors.toList());
    }

    public List<TableSuggestionResponse> getTableSuggestions(Long restaurantId, TableSuggestionRequest request) {
        // 修改：验证餐厅存在但不保存到未使用的变量
        findRestaurantById(restaurantId);
        validateRequestDate(request.date());

        List<RestaurantTable> allTables = tableRepository
                .findAllTablesByRestaurantIdOrdered(restaurantId);

        return allTables.stream()
                .filter(table -> table.getCapacity() >= request.numberOfGuests())
                .sorted(Comparator
                        .comparingInt((RestaurantTable t) -> Math.abs(t.getCapacity() - request.numberOfGuests()))
                        .thenComparing(Comparator.comparing(RestaurantTable::getCapacity)))
                .map(table -> {
                    boolean isAvailable = isTableAvailable(table, request.date(), request.time());
                    return new TableSuggestionResponse(
                            table.getId(),
                            table.getTableNumber(),
                            table.getCapacity(),
                            isAvailable,
                            isAvailable ? "AVAILABLE" : "BOOKED",
                            calculateTableScore(table, request.numberOfGuests()));
                })
                .collect(Collectors.toList());
    }

    private int countAvailableTables(List<RestaurantTable> tables, LocalDate date, LocalTime time) {
        return (int) tables.stream()
                .filter(table -> isTableAvailable(table, date, time))
                .count();
    }

    private boolean isTableAvailable(RestaurantTable table, LocalDate date, LocalTime time) {
        List<com.restaurant.reservation_api.model.Reservation> activeReservations = reservationRepository
                .findActiveReservationsForTable(table.getId(), date);

        return activeReservations.stream()
                .noneMatch(reservation -> isTimeSlotOverlap(
                        reservation.getReservationTime(), time));
    }

    private boolean isTimeSlotOverlap(LocalTime reservedTime, LocalTime requestedTime) {
        LocalTime reservedEndTime = reservedTime.plusMinutes(SLOT_DURATION_MINUTES);
        LocalTime requestedEndTime = requestedTime.plusMinutes(SLOT_DURATION_MINUTES);

        return (requestedTime.isBefore(reservedEndTime) &&
                requestedEndTime.isAfter(reservedTime));
    }

    private List<LocalTime> generateTimeSlots(LocalTime opening, LocalTime closing) {
        List<LocalTime> slots = new ArrayList<>();
        LocalTime current = opening;
        LocalTime lastPossibleTime = closing.minusMinutes(SLOT_DURATION_MINUTES);

        while (!current.isAfter(lastPossibleTime)) {
            slots.add(current);
            current = current.plusMinutes(SLOT_INTERVAL_MINUTES);
        }

        return slots;
    }

    private double calculateTimeScore(LocalTime time) {
        double baseScore = 1.0;

        if (time.equals(LocalTime.of(19, 0)))
            baseScore = 10.0;
        else if (time.equals(LocalTime.of(20, 0)))
            baseScore = 9.0;
        else if (time.equals(LocalTime.of(18, 0)))
            baseScore = 8.0;
        else if (time.equals(LocalTime.of(21, 0)))
            baseScore = 7.0;
        else if (time.equals(LocalTime.of(17, 0)))
            baseScore = 6.0;
        else if (time.equals(LocalTime.of(22, 0)))
            baseScore = 5.0;
        else if (time.getHour() >= 12 && time.getHour() <= 14)
            baseScore = 4.0;

        long minutesFromPeak = Math.abs(time.toSecondOfDay() - LocalTime.of(19, 0).toSecondOfDay()) / 60;
        return Math.max(1.0, baseScore - (minutesFromPeak / 60.0));
    }

    private double calculateTableScore(RestaurantTable table, int partySize) {
        double capacityScore = 1.0 - (Math.abs(table.getCapacity() - partySize) / 10.0);
        double availabilityScore = isTablePopular(table) ? 0.8 : 1.0;

        return (capacityScore * 0.7) + (availabilityScore * 0.3);
    }

    private boolean isTablePopular(RestaurantTable table) {
        long reservationCount = reservationRepository.findByTableIdAndReservationDate(
                table.getId(), LocalDate.now()).size();
        return reservationCount > 3;
    }

    private String getSlotAvailabilityStatus(int availableTables) {
        if (availableTables == 0)
            return "FULLY_BOOKED";
        if (availableTables <= 2)
            return "LIMITED_AVAILABILITY";
        if (availableTables <= 5)
            return "MODERATE_AVAILABILITY";
        return "WIDE_AVAILABILITY";
    }

    private void validateRequestDate(LocalDate date) {
        LocalDate maxDate = LocalDate.now().plusDays(MAX_DAYS_IN_ADVANCE);
        if (date.isAfter(maxDate)) {
            throw new com.restaurant.reservation_api.exception.BusinessException(
                    String.format("Cannot book more than %d days in advance", MAX_DAYS_IN_ADVANCE));
        }

        if (date.isBefore(LocalDate.now())) {
            throw new com.restaurant.reservation_api.exception.BusinessException(
                    "Cannot check availability for past dates");
        }
    }

    private Restaurant findRestaurantById(Long id) {
        return restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with id: " + id));
    }

    private com.restaurant.reservation_api.dto.response.TableResponse mapToTableResponse(RestaurantTable table) {
        return new com.restaurant.reservation_api.dto.response.TableResponse(
                table.getId(),
                table.getTableNumber(),
                table.getCapacity(),
                table.getRestaurant().getId());
    }
}