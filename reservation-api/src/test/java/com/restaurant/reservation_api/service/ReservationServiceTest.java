package com.restaurant.reservation_api.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.restaurant.reservation_api.dto.request.ReservationRequest;
import com.restaurant.reservation_api.dto.response.ReservationResponse;
import com.restaurant.reservation_api.exception.ConflictException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.exception.ValidationException;
import com.restaurant.reservation_api.model.Customer;
import com.restaurant.reservation_api.model.Reservation;
import com.restaurant.reservation_api.model.ReservationStatus;
import com.restaurant.reservation_api.model.Restaurant;
import com.restaurant.reservation_api.model.RestaurantTable;
import com.restaurant.reservation_api.model.TableType;
import com.restaurant.reservation_api.repository.CustomerRepository;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.repository.RestaurantRepository;
import com.restaurant.reservation_api.repository.RestaurantTableRepository;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private RestaurantTableRepository tableRepository;

    @Mock
    private RestaurantRepository restaurantRepository;

    @InjectMocks
    private ReservationService reservationService;

    private Customer testCustomer;
    private Restaurant testRestaurant;
    private RestaurantTable testTable;
    private ReservationRequest validRequest;

    @BeforeEach
    void setUp() {
        // Setup test customer
        testCustomer = new Customer();
        testCustomer.setId(1L);
        testCustomer.setName("John Doe");
        testCustomer.setPhoneNumber("1234567890");

        // Setup test restaurant
        testRestaurant = new Restaurant();
        testRestaurant.setId(1L);
        testRestaurant.setName("Test Restaurant");
        testRestaurant.setOpeningTime(LocalTime.of(10, 0));
        testRestaurant.setClosingTime(LocalTime.of(22, 0));

        // Setup test table
        testTable = new RestaurantTable();
        testTable.setId(1L);
        testTable.setTableNumber("T-01");
        testTable.setCapacity(4);
        testTable.setTableType(TableType.STANDARD_TABLE);
        testTable.setRestaurant(testRestaurant);

        // Setup valid request
        validRequest = new ReservationRequest();
        validRequest.setCustomerId(1L);
        validRequest.setRestaurantId(1L);
        validRequest.setDate(LocalDate.now().plusDays(1));
        validRequest.setTime(LocalTime.of(19, 0));
        validRequest.setGuestCount(2);
    }

    @Test
    void shouldCreateReservationSuccessfully() {
        // Given
        when(customerRepository.findById(1L)).thenReturn(Optional.of(testCustomer));
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(testRestaurant));
        when(tableRepository.findByRestaurantId(1L)).thenReturn(List.of(testTable));
        when(reservationRepository.findByDateAndTimeAndTableAndStatus(
            any(LocalDate.class), any(LocalTime.class), eq(1L), anyList()))
            .thenReturn(Collections.emptyList());
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(invocation -> {
            Reservation r = invocation.getArgument(0);
            r.setId(1L);
            return r;
        });

        // When
        ReservationResponse response = reservationService.createReservation(validRequest);

        // Then
        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals(2, response.getGuestCount());
        assertEquals("PENDING", response.getStatus());
        verify(reservationRepository).save(any(Reservation.class));
    }

    @Test
    void shouldThrowExceptionWhenCustomerNotFound() {
        // Given
        when(customerRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(ResourceNotFoundException.class, () -> {
            reservationService.createReservation(validRequest);
        });
        verify(reservationRepository, never()).save(any());
    }

    @Test
    void shouldThrowExceptionWhenRestaurantNotFound() {
        // Given
        when(customerRepository.findById(1L)).thenReturn(Optional.of(testCustomer));
        when(restaurantRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(ResourceNotFoundException.class, () -> {
            reservationService.createReservation(validRequest);
        });
        verify(reservationRepository, never()).save(any());
    }

    @Test
    void shouldThrowExceptionWhenBookingInThePast() {
        // Given
        validRequest.setDate(LocalDate.now().minusDays(1));
        validRequest.setTime(LocalTime.now().minusHours(1));

        // When & Then
        assertThrows(ValidationException.class, () -> {
            reservationService.createReservation(validRequest);
        });
        verify(reservationRepository, never()).save(any());
    }

    @Test
    void shouldThrowExceptionWhenTableAlreadyBooked() {
        // Given
        Reservation existingReservation = new Reservation();
        existingReservation.setId(1L);
        existingReservation.setStatus(ReservationStatus.PENDING);

        when(customerRepository.findById(1L)).thenReturn(Optional.of(testCustomer));
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(testRestaurant));
        when(tableRepository.findByRestaurantId(1L)).thenReturn(List.of(testTable));
        when(reservationRepository.findByDateAndTimeAndTableAndStatus(
            any(LocalDate.class), any(LocalTime.class), eq(1L), anyList()))
            .thenReturn(List.of(existingReservation));

        // When & Then
        assertThrows(ConflictException.class, () -> {
            reservationService.createReservation(validRequest);
        });
        verify(reservationRepository, never()).save(any());
    }

    @Test
    void shouldThrowExceptionWhenGuestCountExceedsCapacity() {
        // Given
        validRequest.setGuestCount(10); // Exceeds table capacity of 4
        when(customerRepository.findById(1L)).thenReturn(Optional.of(testCustomer));
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(testRestaurant));
        when(tableRepository.findByRestaurantId(1L)).thenReturn(List.of(testTable));
        // Note: reservationRepository.findByDateAndTimeAndTableAndStatus is not called
        // because validateTableCapacity throws exception first

        // When & Then
        assertThrows(ValidationException.class, () -> {
            reservationService.createReservation(validRequest);
        });
        verify(reservationRepository, never()).save(any());
    }

    @Test
    void shouldThrowExceptionWhenBookingOutsideOpeningHours() {
        // Given
        validRequest.setTime(LocalTime.of(23, 0)); // After closing time (22:00)
        when(customerRepository.findById(1L)).thenReturn(Optional.of(testCustomer));
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(testRestaurant));
        // Note: tableRepository.findByRestaurantId is not called
        // because validateOpeningHours throws exception first

        // When & Then
        assertThrows(ValidationException.class, () -> {
            reservationService.createReservation(validRequest);
        });
        verify(reservationRepository, never()).save(any());
    }

    @Test
    void shouldCancelReservationSuccessfully() {
        // Given
        Reservation reservation = new Reservation();
        reservation.setId(1L);
        reservation.setStatus(ReservationStatus.PENDING);
        reservation.setCustomer(testCustomer);
        reservation.setTable(testTable);

        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));
        when(reservationRepository.save(any(Reservation.class))).thenReturn(reservation);

        // When
        reservationService.cancelReservation(1L);

        // Then
        assertEquals(ReservationStatus.CANCELLED, reservation.getStatus());
        verify(reservationRepository).save(reservation);
    }

    @Test
    void shouldThrowExceptionWhenCancellingAlreadyCancelledReservation() {
        // Given
        Reservation reservation = new Reservation();
        reservation.setId(1L);
        reservation.setStatus(ReservationStatus.CANCELLED);

        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));

        // When & Then
        assertThrows(ConflictException.class, () -> {
            reservationService.cancelReservation(1L);
        });
    }

    @Test
    void shouldThrowExceptionWhenCancellingCompletedReservation() {
        // Given
        Reservation reservation = new Reservation();
        reservation.setId(1L);
        reservation.setStatus(ReservationStatus.COMPLETED);

        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));

        // When & Then
        assertThrows(ConflictException.class, () -> {
            reservationService.cancelReservation(1L);
        });
    }

    @Test
    void shouldGetReservationByIdSuccessfully() {
        // Given
        Reservation reservation = new Reservation();
        reservation.setId(1L);
        reservation.setReservationDate(LocalDate.now().plusDays(1));
        reservation.setReservationTime(LocalTime.of(19, 0));
        reservation.setGuestCount(2);
        reservation.setStatus(ReservationStatus.PENDING);
        reservation.setCustomer(testCustomer);
        reservation.setTable(testTable);

        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));

        // When
        ReservationResponse response = reservationService.getReservationById(1L);

        // Then
        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals(2, response.getGuestCount());
        assertEquals("PENDING", response.getStatus());
    }

    @Test
    void shouldThrowExceptionWhenReservationNotFound() {
        // Given
        when(reservationRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(ResourceNotFoundException.class, () -> {
            reservationService.getReservationById(1L);
        });
    }
}

