package com.restaurant.controller;

import com.restaurant.dto.table.TableResponseDTO;
import com.restaurant.mapper.TableMapper;
import com.restaurant.model.TableEntity;
import com.restaurant.service.ReservationService;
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

    public AvailabilityController(ReservationService reservationService, TimeSlotService timeSlotService) {
        this.reservationService = reservationService;
        this.timeSlotService = timeSlotService;
    }

    /**
     * Check table availability for a restaurant at a specific time.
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
     */
    @GetMapping("/restaurant/{restaurantId}/slots")
    public ResponseEntity<List<LocalTime>> getAvailableTimeSlots(
            @PathVariable Long restaurantId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam int guests) {

        // This is a simplified version - in real implementation, you would
        // need to fetch the restaurant and check table availability for each slot
        return ResponseEntity.ok(List.of(
                LocalTime.of(12, 0),
                LocalTime.of(14, 0),
                LocalTime.of(16, 0),
                LocalTime.of(18, 0),
                LocalTime.of(20, 0)));
    }
}
