package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.config.Constants;
import com.restaurant.reservation_api.model.entity.Reservation;
import com.restaurant.reservation_api.model.entity.Restaurant;
import com.restaurant.reservation_api.model.entity.Table;
import com.restaurant.reservation_api.model.enums.ReservationStatus;
import com.restaurant.reservation_api.repository.ReservationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AvailabilityServiceTest {

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private RestaurantService restaurantService;

    @InjectMocks
    private AvailabilityService availabilityService;

    private Restaurant restaurant;
    private Table table;
    private LocalDate testDate;

    @BeforeEach
    void setUp() {
        restaurant = new Restaurant();
        restaurant.setId(1L);
        restaurant.setName("Test Restaurant");
        restaurant.setOpeningTime(LocalTime.of(12, 0));
        restaurant.setClosingTime(LocalTime.of(22, 0));

        table = new Table();
        table.setId(1L);
        table.setCapacity(4);
        table.setRestaurant(restaurant);

        testDate = LocalDate.of(2025, 12, 15);
    }

    @Test
    void calculateAvailableTimeSlots_success_whenRestaurantHasOpenSlots() {
        when(restaurantService.getRestaurantEntity(1L)).thenReturn(restaurant);
        when(reservationRepository.findByRestaurantIdAndDate(anyLong(), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(new ArrayList<>());

        List<LocalTime> slots = availabilityService.calculateAvailableTimeSlots(1L, testDate);

        assertNotNull(slots);
        assertFalse(slots.isEmpty());
        assertEquals(LocalTime.of(12, 0), slots.get(0));
        verify(restaurantService).getRestaurantEntity(1L);
        verify(reservationRepository).findByRestaurantIdAndDate(anyLong(), any(LocalDateTime.class), any(LocalDateTime.class));
    }

    @Test
    void calculateAvailableTimeSlots_returnsEmpty_whenInvalidOperatingHours() {
        restaurant.setOpeningTime(LocalTime.of(22, 0));
        restaurant.setClosingTime(LocalTime.of(12, 0));
        when(restaurantService.getRestaurantEntity(1L)).thenReturn(restaurant);

        List<LocalTime> slots = availabilityService.calculateAvailableTimeSlots(1L, testDate);

        assertTrue(slots.isEmpty());
        verify(restaurantService).getRestaurantEntity(1L);
        verify(reservationRepository, never()).findByRestaurantIdAndDate(anyLong(), any(), any());
    }

    @Test
    void calculateAvailableTimeSlots_returnsEmpty_whenClosingTimeEqualsOpeningTime() {
        restaurant.setOpeningTime(LocalTime.of(12, 0));
        restaurant.setClosingTime(LocalTime.of(12, 0));
        when(restaurantService.getRestaurantEntity(1L)).thenReturn(restaurant);

        List<LocalTime> slots = availabilityService.calculateAvailableTimeSlots(1L, testDate);

        assertTrue(slots.isEmpty());
        verify(restaurantService).getRestaurantEntity(1L);
    }

    @Test
    void calculateAvailableTimeSlots_filtersOutConflictingReservations() {
        when(restaurantService.getRestaurantEntity(1L)).thenReturn(restaurant);

        Reservation conflictingReservation = new Reservation();
        conflictingReservation.setId(1L);
        conflictingReservation.setReservationDateTime(testDate.atTime(14, 0));
        conflictingReservation.setStatus(ReservationStatus.CONFIRMED);
        conflictingReservation.setTable(table);

        when(reservationRepository.findByRestaurantIdAndDate(anyLong(), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(List.of(conflictingReservation));

        List<LocalTime> slots = availabilityService.calculateAvailableTimeSlots(1L, testDate);

        assertNotNull(slots);
        assertFalse(slots.contains(LocalTime.of(14, 0)));
        assertTrue(slots.contains(LocalTime.of(12, 0)));
        assertTrue(slots.contains(LocalTime.of(16, 0)));
    }

    @Test
    void calculateAvailableTimeSlots_filtersOutPendingReservations() {
        when(restaurantService.getRestaurantEntity(1L)).thenReturn(restaurant);

        Reservation pendingReservation = new Reservation();
        pendingReservation.setId(1L);
        pendingReservation.setReservationDateTime(testDate.atTime(16, 0));
        pendingReservation.setStatus(ReservationStatus.PENDING);
        pendingReservation.setTable(table);

        when(reservationRepository.findByRestaurantIdAndDate(anyLong(), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(List.of(pendingReservation));

        List<LocalTime> slots = availabilityService.calculateAvailableTimeSlots(1L, testDate);

        assertFalse(slots.contains(LocalTime.of(16, 0)));
    }

    @Test
    void calculateAvailableTimeSlots_ignoresCancelledAndCompletedReservations() {
        when(restaurantService.getRestaurantEntity(1L)).thenReturn(restaurant);

        Reservation cancelledReservation = new Reservation();
        cancelledReservation.setId(1L);
        cancelledReservation.setReservationDateTime(testDate.atTime(14, 0));
        cancelledReservation.setStatus(ReservationStatus.CANCELLED);
        cancelledReservation.setTable(table);

        Reservation completedReservation = new Reservation();
        completedReservation.setId(2L);
        completedReservation.setReservationDateTime(testDate.atTime(16, 0));
        completedReservation.setStatus(ReservationStatus.COMPLETED);
        completedReservation.setTable(table);

        when(reservationRepository.findByRestaurantIdAndDate(anyLong(), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(List.of(cancelledReservation, completedReservation));

        List<LocalTime> slots = availabilityService.calculateAvailableTimeSlots(1L, testDate);

        assertTrue(slots.contains(LocalTime.of(14, 0)));
        assertTrue(slots.contains(LocalTime.of(16, 0)));
    }

    @Test
    void checkTableAvailability_returnsTrue_whenNoConflicts() {
        LocalDateTime reservationDateTime = testDate.atTime(14, 0);
        int durationHours = Constants.RESERVATION_SLOT_DURATION_HOURS;

        when(reservationRepository.findConflictingReservations(
                eq(table.getId()),
                anyList(),
                any(LocalDateTime.class),
                any(LocalDateTime.class),
                any(LocalDateTime.class)
        )).thenReturn(new ArrayList<>());

        boolean available = availabilityService.checkTableAvailability(table, reservationDateTime, durationHours);

        assertTrue(available);
        verify(reservationRepository).findConflictingReservations(anyLong(), anyList(), any(), any(), any());
    }

    @Test
    void checkTableAvailability_returnsFalse_whenTimeSlotConflicts() {
        LocalDateTime reservationDateTime = testDate.atTime(14, 0);
        int durationHours = Constants.RESERVATION_SLOT_DURATION_HOURS;

        Reservation existingReservation = new Reservation();
        existingReservation.setId(1L);
        existingReservation.setReservationDateTime(testDate.atTime(14, 0));
        existingReservation.setStatus(ReservationStatus.CONFIRMED);
        existingReservation.setTable(table);

        when(reservationRepository.findConflictingReservations(
                eq(table.getId()),
                anyList(),
                any(LocalDateTime.class),
                any(LocalDateTime.class),
                any(LocalDateTime.class)
        )).thenReturn(List.of(existingReservation));

        boolean available = availabilityService.checkTableAvailability(table, reservationDateTime, durationHours);

        assertFalse(available);
    }

    @Test
    void checkTableAvailability_returnsFalse_whenOverlappingSlots() {
        LocalDateTime reservationDateTime = testDate.atTime(15, 0);
        int durationHours = Constants.RESERVATION_SLOT_DURATION_HOURS;

        Reservation existingReservation = new Reservation();
        existingReservation.setId(1L);
        existingReservation.setReservationDateTime(testDate.atTime(14, 0));
        existingReservation.setStatus(ReservationStatus.PENDING);
        existingReservation.setTable(table);

        when(reservationRepository.findConflictingReservations(
                eq(table.getId()),
                anyList(),
                any(LocalDateTime.class),
                any(LocalDateTime.class),
                any(LocalDateTime.class)
        )).thenReturn(List.of(existingReservation));

        boolean available = availabilityService.checkTableAvailability(table, reservationDateTime, durationHours);

        assertFalse(available);
    }

    @Test
    void checkTableAvailability_returnsTrue_whenAdjacentSlots() {
        LocalDateTime reservationDateTime = testDate.atTime(16, 0);
        int durationHours = Constants.RESERVATION_SLOT_DURATION_HOURS;

        Reservation existingReservation = new Reservation();
        existingReservation.setId(1L);
        existingReservation.setReservationDateTime(testDate.atTime(14, 0));
        existingReservation.setStatus(ReservationStatus.CONFIRMED);
        existingReservation.setTable(table);

        when(reservationRepository.findConflictingReservations(
                eq(table.getId()),
                anyList(),
                any(LocalDateTime.class),
                any(LocalDateTime.class),
                any(LocalDateTime.class)
        )).thenReturn(List.of(existingReservation));

        boolean available = availabilityService.checkTableAvailability(table, reservationDateTime, durationHours);

        assertTrue(available);
    }

    @Test
    void checkTableAvailability_handlesEdgeCases_exactOverlap() {
        LocalDateTime reservationDateTime = testDate.atTime(14, 0);
        int durationHours = Constants.RESERVATION_SLOT_DURATION_HOURS;

        Reservation existingReservation = new Reservation();
        existingReservation.setId(1L);
        existingReservation.setReservationDateTime(testDate.atTime(14, 0));
        existingReservation.setStatus(ReservationStatus.CONFIRMED);
        existingReservation.setTable(table);

        when(reservationRepository.findConflictingReservations(
                eq(table.getId()),
                anyList(),
                any(LocalDateTime.class),
                any(LocalDateTime.class),
                any(LocalDateTime.class)
        )).thenReturn(List.of(existingReservation));

        boolean available = availabilityService.checkTableAvailability(table, reservationDateTime, durationHours);

        assertFalse(available);
    }
}

