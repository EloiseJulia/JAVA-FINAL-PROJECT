package com.restaurant.reservationapi.service;

import com.restaurant.reservationapi.config.AppConstraints;
import com.restaurant.reservationapi.dto.request.AvailabilityRequest;
import com.restaurant.reservationapi.dto.response.AvailabilityResponse;
import com.restaurant.reservationapi.dto.response.TableAvailability;
import com.restaurant.reservationapi.dto.response.TimeSlot;
import com.restaurant.reservationapi.exception.ResourceNotFoundException;
import com.restaurant.reservationapi.exception.ValidationException;
import com.restaurant.reservationapi.model.DiningTable;
import com.restaurant.reservationapi.model.Reservation;
import com.restaurant.reservationapi.model.ReservationStatus;
import com.restaurant.reservationapi.model.Restaurant;
import com.restaurant.reservationapi.repository.RestaurantRepository;
import com.restaurant.reservationapi.repository.TableRepository;
import com.restaurant.reservationapi.util.DtoConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

@Service
public class AvailabilityService {

    @Autowired
    private TableRepository tableRepository;

    @Autowired
    private RestaurantRepository restaurantRepository;

    @Autowired
    private ReservationService reservationService;

    @Autowired
    private DtoConverter dtoConverter;

    public AvailabilityResponse checkAvailability(AvailabilityRequest request) {
        validateRequest(request);

        Restaurant restaurant = getRestaurantById(request.getRestaurantId());
        List<DiningTable> tables = tableRepository.findByRestaurantId(request.getRestaurantId());

        List<TableAvailability> tableAvailabilities = calculateTableAvailabilities(tables, request.getDate());

        return new AvailabilityResponse(request.getRestaurantId(), request.getDate(), tableAvailabilities);
    }

    private void validateRequest(AvailabilityRequest request) {
        if (request.getDate().isBefore(LocalDateTime.now())) {
            throw new ValidationException("Cannot check availability for past times");
        }
    }

    private Restaurant getRestaurantById(Long id) {
        return restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found: " + id));
    }

    private List<TableAvailability> calculateTableAvailabilities(List<DiningTable> tables, LocalDateTime queryDate) {
        List<TableAvailability> result = new ArrayList<>();
        for (DiningTable table : tables) {
            List<TimeSlot> freeSlots = calculateFreeIntervals(table, queryDate);
            result.add(new TableAvailability(dtoConverter.toTableResponse(table), freeSlots));
        }
        return result;
    }

    private List<TimeSlot> calculateFreeIntervals(DiningTable table, LocalDateTime queryDateTime) {
        Restaurant restaurant = table.getRestaurant();
        LocalDateTime dayStart = getEffectiveStartTime(queryDateTime, restaurant.getOpeningTime());
        LocalDateTime dayEnd = queryDateTime.toLocalDate().atTime(restaurant.getClosingTime());

        // 修复：使用正确的方法名 findReservationsWithinTimeRange
        List<Reservation> reservations = reservationService.findReservationsWithinTimeRange(
                table.getId(),
                dayStart,
                dayEnd,
                Arrays.asList(ReservationStatus.PENDING, ReservationStatus.CONFIRMED)
        );
        reservations.sort(Comparator.comparing(Reservation::getReservationTime));

        List<TimeSlot> freeSlots = buildFreeSlots(dayStart, dayEnd, reservations);

        // 过滤掉持续时间不足2小时的时段
        freeSlots.removeIf(slot ->
                Duration.between(slot.getStartTime(), slot.getEndTime()).toHours() < AppConstraints.RESERVATION_DURATION_HOURS
        );

        return freeSlots;
    }

    private LocalDateTime getEffectiveStartTime(LocalDateTime queryDateTime, LocalTime openingTime) {
        LocalDateTime dayStart = queryDateTime.toLocalDate().atTime(openingTime);
        return queryDateTime.isAfter(dayStart) ? queryDateTime : dayStart;
    }

    private List<TimeSlot> buildFreeSlots(LocalDateTime dayStart, LocalDateTime dayEnd, List<Reservation> reservations) {
        List<TimeSlot> freeSlots = new ArrayList<>();
        LocalDateTime pointer = dayStart;

        for (Reservation r : reservations) {
            if (pointer.isBefore(r.getReservationTime())) {
                freeSlots.add(new TimeSlot(pointer, r.getReservationTime()));
            }
            if (r.getEndTime().isAfter(pointer)) {
                pointer = r.getEndTime();
            }
        }

        if (pointer.isBefore(dayEnd)) {
            freeSlots.add(new TimeSlot(pointer, dayEnd));
        }

        return freeSlots;
    }
}