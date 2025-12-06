package com.restaurant.controller;

import com.restaurant.dto.table.TableResponseDTO;
import com.restaurant.mapper.TableMapper;
import com.restaurant.model.Restaurant;
import com.restaurant.model.TableEntity;
import com.restaurant.service.ReservationService;
import com.restaurant.service.RestaurantService;
import com.restaurant.service.TimeSlotService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Controller for availability checking.
 */
@RestController
@RequestMapping("/availability")
public class AvailabilityController {

    private final ReservationService reservationService;
    private final TimeSlotService timeSlotService;
    private final RestaurantService restaurantService;

    public AvailabilityController(ReservationService reservationService,
            TimeSlotService timeSlotService,
            RestaurantService restaurantService) {
        this.reservationService = reservationService;
        this.timeSlotService = timeSlotService;
        this.restaurantService = restaurantService;
    }

    /**
     * Check table availability for a restaurant at a specific time.
     * GET /availability/restaurant/{restaurantId}?time=2025-12-15T19:00:00&guests=4
     */
    @GetMapping("/restaurant/{restaurantId}")
    public ResponseEntity<List<TableResponseDTO>> checkTableAvailability(
            @PathVariable Long restaurantId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime time,
            @RequestParam int guests) {

        List<TableEntity> availableTables = reservationService.checkAvailability(restaurantId, time, guests);
        List<TableResponseDTO> dtos = availableTables.stream()
                .map(TableMapper::toDTO)
                .collect(Collectors.toList());

        return ResponseEntity.ok(dtos);
    }

    /**
     * Get available time slots for a restaurant on a specific date.
     * GET /availability/restaurant/{restaurantId}/slots?date=2025-12-15&guests=2
     */
    @GetMapping("/restaurant/{restaurantId}/slots")
    public ResponseEntity<List<LocalTime>> getAvailableTimeSlots(
            @PathVariable Long restaurantId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam int guests) {

        Restaurant restaurant = restaurantService.getRestaurantById(restaurantId);

        // Use TimeSlotService to get available slots
        List<LocalTime> availableSlots = timeSlotService.generateAvailableTimeSlots(
                restaurant, date, guests, reservationService);

        return ResponseEntity.ok(availableSlots);
    }

    /**
     * Check if a specific time slot is available.
     * GET
     * /availability/restaurant/{restaurantId}/check?time=2025-12-15T19:00:00&guests=2
     */
    @GetMapping("/restaurant/{restaurantId}/check")
    public ResponseEntity<Boolean> checkTimeSlotAvailability(
            @PathVariable Long restaurantId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime time,
            @RequestParam int guests) {

        Restaurant restaurant = restaurantService.getRestaurantById(restaurantId);

        boolean isAvailable = timeSlotService.isTimeSlotAvailable(
                restaurant, time, guests, reservationService);

        return ResponseEntity.ok(isAvailable);
    }

    /**
     * Get the next available time slot for immediate booking.
     * GET /availability/restaurant/{restaurantId}/next?date=2025-12-15&guests=2
     */
    @GetMapping("/restaurant/{restaurantId}/next")
    public ResponseEntity<LocalTime> getNextAvailableSlot(
            @PathVariable Long restaurantId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam int guests) {

        Restaurant restaurant = restaurantService.getRestaurantById(restaurantId);

        LocalTime nextSlot = timeSlotService.getNextAvailableSlot(
                restaurant, date, guests, reservationService);

        if (nextSlot == null) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(nextSlot);
    }
}
