package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.CreateReservationRequest;
import com.restaurant.reservation_api.dto.response.ReservationResponse;
import com.restaurant.reservation_api.exception.ConflictException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.exception.ValidationException;
import com.restaurant.reservation_api.model.*;
import com.restaurant.reservation_api.repository.CustomerRepository;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.repository.RestaurantTableRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collections;
import java.util.List;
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

    private Customer customer;
    private RestaurantTable table;
    private Restaurant restaurant;
    private CreateReservationRequest request;

    @BeforeEach
    void setUp() {
        restaurant = new Restaurant();
        restaurant.setId(1L);
        restaurant.setName("Java Bistro");
        restaurant.setOpenTime(LocalTime.of(10, 0));
        restaurant.setCloseTime(LocalTime.of(22, 0));

        table = new RestaurantTable();
        table.setId(1L);
        table.setCapacity(4);
        table.setRestaurant(restaurant);

        customer = new Customer();
        customer.setId(1L);
        customer.setEmail("test@test.com");

        request = new CreateReservationRequest();
        request.setCustomerId(1L);
        request.setTableId(1L);
        request.setDate(LocalDate.now().plusDays(1));
        request.setTime(LocalTime.of(18, 0));
        request.setNumGuests(2);
    }

    @Test
    void shouldCreateReservationSuccessfully() {
        // Given
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(tableRepository.findById(1L)).thenReturn(Optional.of(table));
        when(reservationRepository.findByTableIdAndDateAndStatusNot(any(), any(), any()))
                .thenReturn(Collections.emptyList());
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(invocation -> {
            Reservation r = invocation.getArgument(0);
            r.setId(100L);
            r.setStatus(ReservationStatus.CONFIRMED);
            return r;
        });

        // When
        ReservationResponse response = reservationService.createReservation(request);

        // Then
        assertNotNull(response);
        assertEquals(100L, response.getId());
        assertEquals(ReservationStatus.CONFIRMED, response.getStatus());
        verify(reservationRepository).save(any(Reservation.class));
    }

    @Test
    void shouldThrowExceptionWhenTableNotFound() {
        // Given
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(tableRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(ResourceNotFoundException.class, () -> {
            reservationService.createReservation(request);
        });
    }

    @Test
    void shouldThrowExceptionWhenCapacityExceeded() {
        // Given
        request.setNumGuests(10);
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(tableRepository.findById(1L)).thenReturn(Optional.of(table));

        // When & Then
        assertThrows(ValidationException.class, () -> {
            reservationService.createReservation(request);
        });
    }

    @Test
    void shouldThrowExceptionWhenDoubleBookingOccurs() {
        // Given
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(tableRepository.findById(1L)).thenReturn(Optional.of(table));

        Reservation existing = new Reservation();
        existing.setTime(LocalTime.of(18, 0));
        existing.setStatus(ReservationStatus.CONFIRMED);

        when(reservationRepository.findByTableIdAndDateAndStatusNot(any(), any(), any()))
                .thenReturn(List.of(existing));

        // When & Then
        assertThrows(ConflictException.class, () -> {
            reservationService.createReservation(request);
        });
    }

    @Test
    void shouldCancelReservationSuccessfully() {
        // Given
        Reservation reservation = new Reservation();
        reservation.setId(1L);
        reservation.setStatus(ReservationStatus.CONFIRMED);
        reservation.setCustomer(customer);
        reservation.setTable(table);

        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));
        when(reservationRepository.save(any(Reservation.class))).thenReturn(reservation);

        // When
        ReservationResponse response = reservationService.cancelReservation(1L);

        // Then
        assertEquals(ReservationStatus.CANCELLED, response.getStatus());
    }
}