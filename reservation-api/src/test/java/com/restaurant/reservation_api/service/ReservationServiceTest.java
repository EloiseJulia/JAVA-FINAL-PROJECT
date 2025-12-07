package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.CreateReservationRequest;
import com.restaurant.reservation_api.exception.ConflictException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.exception.ValidationException;
import com.restaurant.reservation_api.model.*;
import com.restaurant.reservation_api.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    private static final Long RESTAURANT_ID = 1L;
    private static final Long TABLE_ID = 1L;
    private static final Long CUSTOMER_ID = 1L;
    private static final Long RESERVATION_ID = 99L;

    @Mock
    private ReservationRepository reservationRepository;
    @Mock
    private RestaurantTableRepository tableRepository;
    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private ReservationService reservationService;

    private Restaurant restaurant;
    private RestaurantTable table;
    private Customer customer;

    @BeforeEach
    void setUp() {
        restaurant = new Restaurant();
        restaurant.setId(RESTAURANT_ID);
        restaurant.setOpeningTime(LocalTime.of(10, 0));
        restaurant.setClosingTime(LocalTime.of(22, 0));

        table = new RestaurantTable();
        table.setId(TABLE_ID);
        table.setCapacity(4);
        table.setRestaurant(restaurant);

        customer = new Customer();
        customer.setId(CUSTOMER_ID);
    }

    @Test
    void createReservation_Success() {
        LocalDateTime futureTime = LocalDateTime.now().plusDays(1).withHour(12).withMinute(0);
        CreateReservationRequest request = new CreateReservationRequest(
                CUSTOMER_ID, TABLE_ID, futureTime, 2);

        when(tableRepository.findByIdWithLock(TABLE_ID)).thenReturn(Optional.of(table));
        when(customerRepository.findById(CUSTOMER_ID)).thenReturn(Optional.of(customer));

        when(reservationRepository.findPotentialConflictsForTable(any(), any(), any(), any()))
                .thenReturn(Collections.emptyList());

        when(reservationRepository.save(any(Reservation.class))).thenAnswer(invocation -> {
            Reservation r = invocation.getArgument(0);
            r.setId(RESERVATION_ID);
            return r;
        });

        Reservation result = reservationService.createReservation(request);

        assertNotNull(result);
        assertEquals(ReservationStatus.PENDING, result.getStatus());
        verify(reservationRepository).save(any(Reservation.class));
    }

    @Test
    void createReservation_CapacityExceeded_ThrowsValidation() {
        LocalDateTime futureTime = LocalDateTime.now().plusDays(1).withHour(12).withMinute(0);
        CreateReservationRequest request = new CreateReservationRequest(
                CUSTOMER_ID, TABLE_ID, futureTime, 5);

        when(tableRepository.findByIdWithLock(TABLE_ID)).thenReturn(Optional.of(table));
        when(customerRepository.findById(CUSTOMER_ID)).thenReturn(Optional.of(customer));

        assertThrows(ValidationException.class, () -> {
            reservationService.createReservation(request);
        });

        verify(reservationRepository, never()).findPotentialConflictsForTable(any(), any(), any(), any());
    }

    @Test
    void createReservation_TimeConflict_ThrowsConflict() {
        LocalDateTime futureTime = LocalDateTime.now().plusDays(1).withHour(12).withMinute(0);
        CreateReservationRequest request = new CreateReservationRequest(
                CUSTOMER_ID, TABLE_ID, futureTime, 2);

        Reservation conflictingReservation = new Reservation();
        conflictingReservation.setId(200L);
        conflictingReservation.setReservationTime(futureTime.plusMinutes(30));
        conflictingReservation.setTable(table);
        conflictingReservation.setStatus(ReservationStatus.CONFIRMED);

        when(tableRepository.findByIdWithLock(TABLE_ID)).thenReturn(Optional.of(table));
        when(customerRepository.findById(CUSTOMER_ID)).thenReturn(Optional.of(customer));

        when(reservationRepository.findPotentialConflictsForTable(any(), any(), any(), any()))
                .thenReturn(List.of(conflictingReservation));

        assertThrows(ConflictException.class, () -> {
            reservationService.createReservation(request);
        });
    }

    @Test
    void createReservation_OutsideOpeningHours_ThrowsConflict() {
        LocalDateTime outsideHours = LocalDateTime.now().plusDays(1).withHour(23).withMinute(0);
        CreateReservationRequest request = new CreateReservationRequest(
                CUSTOMER_ID, TABLE_ID, outsideHours, 2);

        when(tableRepository.findByIdWithLock(TABLE_ID)).thenReturn(Optional.of(table));
        when(customerRepository.findById(CUSTOMER_ID)).thenReturn(Optional.of(customer));

        assertThrows(ConflictException.class, () -> {
            reservationService.createReservation(request);
        });
    }

    @Test
    void createReservation_CustomerNotFound_ThrowsNotFound() {
        LocalDateTime futureTime = LocalDateTime.now().plusDays(1).withHour(12).withMinute(0);
        CreateReservationRequest request = new CreateReservationRequest(
                999L, TABLE_ID, futureTime, 2);

        when(tableRepository.findByIdWithLock(TABLE_ID)).thenReturn(Optional.of(table));
        when(customerRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            reservationService.createReservation(request);
        });
    }

    @Test
    void cancelReservation_Success() {
        Reservation reservation = new Reservation();
        reservation.setId(100L);
        reservation.setStatus(ReservationStatus.CONFIRMED);

        when(reservationRepository.findById(100L)).thenReturn(Optional.of(reservation));

        reservationService.cancelReservation(100L);

        assertEquals(ReservationStatus.CANCELLED, reservation.getStatus());
        verify(reservationRepository).save(reservation);
    }

    @Test
    void cancelReservation_AlreadyCompleted_ThrowsConflict() {
        Reservation reservation = new Reservation();
        reservation.setId(100L);
        reservation.setStatus(ReservationStatus.COMPLETED);

        when(reservationRepository.findById(100L)).thenReturn(Optional.of(reservation));

        assertThrows(ConflictException.class, () -> {
            reservationService.cancelReservation(100L);
        });
    }
}