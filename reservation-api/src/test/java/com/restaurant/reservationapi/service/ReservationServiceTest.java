package com.restaurant.reservationapi.service;

import com.restaurant.reservationapi.config.ReservationProperties;
import com.restaurant.reservationapi.dto.request.ReservationRequestDTO;
import com.restaurant.reservationapi.dto.response.ReservationResponseDTO;
import com.restaurant.reservationapi.exception.BusinessException;
import com.restaurant.reservationapi.exception.ResourceNotFoundException;
import com.restaurant.reservationapi.model.Customer;
import com.restaurant.reservationapi.model.Reservation;
import com.restaurant.reservationapi.model.ReservationStatus;
import com.restaurant.reservationapi.model.Restaurant;
import com.restaurant.reservationapi.model.RestaurantTable;
import com.restaurant.reservationapi.repository.CustomerRepository;
import com.restaurant.reservationapi.repository.ReservationRepository;
import com.restaurant.reservationapi.repository.RestaurantRepository;
import com.restaurant.reservationapi.repository.TableRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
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
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ReservationService Unit Tests")
class ReservationServiceTest {

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private TableRepository tableRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private RestaurantRepository restaurantRepository;

    @Mock
    private ReservationProperties reservationProperties;

    @InjectMocks
    private ReservationService reservationService;

    private Restaurant restaurant;
    private RestaurantTable table;
    private Customer customer;
    private LocalDateTime futureDateTime;

    @BeforeEach
    void setUp() {
        restaurant = Restaurant.builder()
                .id(1L)
                .name("Test Restaurant")
                .address("123 Test St")
                .openTime(LocalTime.of(11, 0))
                .closeTime(LocalTime.of(22, 0))
                .build();

        table = RestaurantTable.builder()
                .id(1L)
                .tableNumber("T1")
                .capacity(4)
                .restaurant(restaurant)
                .build();

        customer = Customer.builder()
                .id(1L)
                .email("test@example.com")
                .name("Test Customer")
                .build();

        futureDateTime = LocalDateTime.now().plusDays(1).withHour(19).withMinute(0);

        when(reservationProperties.getSlotDurationMinutes()).thenReturn(120);
    }

    @Test
    @DisplayName("Should create reservation successfully when all validations pass")
    void shouldCreateReservationSuccessfully() {
        // Given
        ReservationRequestDTO request = new ReservationRequestDTO(
                1L, 1L, futureDateTime, 2);

        when(tableRepository.findById(1L)).thenReturn(Optional.of(table));
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(reservationRepository.existsConflictingReservation(anyLong(), any(), any()))
                .thenReturn(false);

        Reservation savedReservation = Reservation.builder()
                .id(1L)
                .table(table)
                .customer(customer)
                .reservationTime(futureDateTime)
                .endTime(futureDateTime.plusMinutes(120))
                .durationMinutes(120)
                .numGuests(2)
                .status(ReservationStatus.PENDING)
                .build();

        when(reservationRepository.save(any(Reservation.class))).thenReturn(savedReservation);

        // When
        ReservationResponseDTO result = reservationService.createReservation(request);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.id());
        assertEquals(ReservationStatus.PENDING, result.status());
        assertEquals(2, result.numGuests());
        verify(reservationRepository).save(any(Reservation.class));
    }

    @Test
    @DisplayName("Should throw BusinessException when table is already booked")
    void shouldThrowExceptionWhenTableAlreadyBooked() {
        // Given
        ReservationRequestDTO request = new ReservationRequestDTO(
                1L, 1L, futureDateTime, 2);

        when(tableRepository.findById(1L)).thenReturn(Optional.of(table));
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(reservationRepository.existsConflictingReservation(anyLong(), any(), any()))
                .thenReturn(true);

        // When & Then
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            reservationService.createReservation(request);
        });

        assertEquals("Table is already booked for the requested time", exception.getMessage());
        verify(reservationRepository, never()).save(any(Reservation.class));
    }

    @Test
    @DisplayName("Should throw BusinessException when number of guests exceeds table capacity")
    void shouldThrowExceptionWhenCapacityExceeded() {
        // Given
        ReservationRequestDTO request = new ReservationRequestDTO(
                1L, 1L, futureDateTime, 10); // 10 guests, but table capacity is 4

        when(tableRepository.findById(1L)).thenReturn(Optional.of(table));
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));

        // When & Then
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            reservationService.createReservation(request);
        });

        assertEquals("Number of guests exceeds table capacity", exception.getMessage());
        verify(reservationRepository, never()).save(any(Reservation.class));
    }

    @Test
    @DisplayName("Should throw BusinessException when reservation time is in the past")
    void shouldThrowExceptionWhenReservationTimeInPast() {
        // Given
        LocalDateTime pastDateTime = LocalDateTime.now().minusHours(1);
        ReservationRequestDTO request = new ReservationRequestDTO(
                1L, 1L, pastDateTime, 2);

        when(tableRepository.findById(1L)).thenReturn(Optional.of(table));
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));

        // When & Then
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            reservationService.createReservation(request);
        });

        assertEquals("Reservation time must be in the future", exception.getMessage());
        verify(reservationRepository, never()).save(any(Reservation.class));
    }

    @Test
    @DisplayName("Should throw BusinessException when reservation time is outside operating hours")
    void shouldThrowExceptionWhenOutsideOperatingHours() {
        // Given
        LocalDateTime outsideHoursDateTime = LocalDateTime.now().plusDays(1).withHour(23).withMinute(0);
        ReservationRequestDTO request = new ReservationRequestDTO(
                1L, 1L, outsideHoursDateTime, 2);

        when(tableRepository.findById(1L)).thenReturn(Optional.of(table));
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));

        // When & Then
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            reservationService.createReservation(request);
        });

        assertEquals("Reservation time is outside restaurant operating hours", exception.getMessage());
        verify(reservationRepository, never()).save(any(Reservation.class));
    }
}

