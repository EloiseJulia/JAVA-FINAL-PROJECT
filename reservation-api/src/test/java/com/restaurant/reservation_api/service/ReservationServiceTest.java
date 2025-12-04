package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.CreateReservationRequest;
import com.restaurant.reservation_api.exception.ConflictException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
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
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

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
        restaurant.setId(1L);
        restaurant.setOpeningTime(LocalTime.of(10, 0));
        restaurant.setClosingTime(LocalTime.of(22, 0));

        table = new RestaurantTable();
        table.setId(1L);
        table.setCapacity(4);
        table.setRestaurant(restaurant);

        customer = new Customer();
        customer.setId(1L);
    }

    @Test
    void createReservation_Success() {
        CreateReservationRequest request = new CreateReservationRequest(
                1L, 1L, LocalDateTime.of(2026, 1, 1, 12, 0), 2);

        when(tableRepository.findById(1L)).thenReturn(Optional.of(table));
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(reservationRepository.existsConflictingReservation(any(), any(), any(), any()))
                .thenReturn(false);

        when(reservationRepository.save(any(Reservation.class))).thenAnswer(invocation -> {
            Reservation r = invocation.getArgument(0);
            r.setId(99L);
            return r;
        });

        Reservation result = reservationService.createReservation(request);

        assertNotNull(result);
        assertEquals(ReservationStatus.CONFIRMED, result.getStatus());
        verify(reservationRepository).save(any(Reservation.class));
    }

    @Test
    void createReservation_CapacityExceeded_ThrowsConflict() {
        CreateReservationRequest request = new CreateReservationRequest(
                1L, 1L, LocalDateTime.of(2026, 1, 1, 12, 0), 5);
        when(tableRepository.findById(1L)).thenReturn(Optional.of(table));
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));

        assertThrows(ConflictException.class, () -> {
            reservationService.createReservation(request);
        });
    }

    @Test
    void createReservation_TimeConflict_ThrowsConflict() {
        CreateReservationRequest request = new CreateReservationRequest(
                1L, 1L, LocalDateTime.of(2026, 1, 1, 12, 0), 2);
        when(tableRepository.findById(1L)).thenReturn(Optional.of(table));
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));

        when(reservationRepository.existsConflictingReservation(any(), any(), any(), any()))
                .thenReturn(true);

        assertThrows(ConflictException.class, () -> {
            reservationService.createReservation(request);
        });
    }

    @Test
    void createReservation_OutsideOpeningHours_ThrowsConflict() {
        CreateReservationRequest request = new CreateReservationRequest(
                1L, 1L, LocalDateTime.of(2026, 1, 1, 21, 0), 2);

        when(tableRepository.findById(1L)).thenReturn(Optional.of(table));
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));

        assertThrows(ConflictException.class, () -> {
            reservationService.createReservation(request);
        });
    }

    @Test
    void createReservation_CustomerNotFound_ThrowsNotFound() {
        CreateReservationRequest request = new CreateReservationRequest(
                999L, 1L, LocalDateTime.of(2026, 1, 1, 12, 0), 2);
        when(tableRepository.findById(1L)).thenReturn(Optional.of(table));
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