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
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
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
                .city("Test City")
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
        // Restaurant closes at 22:00, reservation at 21:00 + 2 hours = 23:00 (outside hours)
        LocalDateTime outsideHoursDateTime = LocalDateTime.now().plusDays(1).withHour(21).withMinute(0);
        ReservationRequestDTO request = new ReservationRequestDTO(
                1L, 1L, outsideHoursDateTime, 2);

        when(tableRepository.findById(1L)).thenReturn(Optional.of(table));
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        // Note: existsConflictingReservation won't be called because validation fails first

        // When & Then
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            reservationService.createReservation(request);
        });

        assertEquals("Reservation time is outside restaurant operating hours", exception.getMessage());
        verify(reservationRepository, never()).existsConflictingReservation(anyLong(), any(), any());
        verify(reservationRepository, never()).save(any(Reservation.class));
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when table not found")
    void shouldThrowExceptionWhenTableNotFound() {
        // Given
        ReservationRequestDTO request = new ReservationRequestDTO(
                1L, 999L, futureDateTime, 2);

        when(tableRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
            reservationService.createReservation(request);
        });

        assertTrue(exception.getMessage().contains("Table not found"));
        verify(reservationRepository, never()).save(any(Reservation.class));
    }

    @Test
    @DisplayName("Should cancel reservation successfully when status is PENDING")
    void shouldCancelReservationSuccessfully() {
        // Given
        Reservation reservation = Reservation.builder()
                .id(1L)
                .table(table)
                .customer(customer)
                .reservationTime(futureDateTime)
                .endTime(futureDateTime.plusMinutes(120))
                .durationMinutes(120)
                .numGuests(2)
                .status(ReservationStatus.PENDING)
                .build();

        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));
        when(reservationRepository.save(any(Reservation.class))).thenReturn(reservation);

        // When
        ReservationResponseDTO result = reservationService.cancelReservation(1L);

        // Then
        assertNotNull(result);
        assertEquals(ReservationStatus.CANCELLED, result.status());
        verify(reservationRepository).save(any(Reservation.class));
    }

    @Test
    @DisplayName("Should throw BusinessException when trying to cancel already cancelled reservation")
    void shouldThrowExceptionWhenCancellingCancelledReservation() {
        // Given
        Reservation cancelledReservation = Reservation.builder()
                .id(1L)
                .table(table)
                .customer(customer)
                .reservationTime(futureDateTime)
                .endTime(futureDateTime.plusMinutes(120))
                .durationMinutes(120)
                .numGuests(2)
                .status(ReservationStatus.CANCELLED)
                .build();

        when(reservationRepository.findById(1L)).thenReturn(Optional.of(cancelledReservation));

        // When & Then
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            reservationService.cancelReservation(1L);
        });

        assertEquals("Reservation can no longer be cancelled", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw BusinessException when trying to cancel completed reservation")
    void shouldThrowExceptionWhenCancellingCompletedReservation() {
        // Given
        Reservation completedReservation = Reservation.builder()
                .id(1L)
                .table(table)
                .customer(customer)
                .reservationTime(futureDateTime)
                .endTime(futureDateTime.plusMinutes(120))
                .durationMinutes(120)
                .numGuests(2)
                .status(ReservationStatus.COMPLETED)
                .build();

        when(reservationRepository.findById(1L)).thenReturn(Optional.of(completedReservation));

        // When & Then
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            reservationService.cancelReservation(1L);
        });

        assertEquals("Reservation can no longer be cancelled", exception.getMessage());
    }

    @Test
    @DisplayName("Should confirm reservation when status is PENDING")
    void shouldConfirmPendingReservation() {
        Reservation reservation = Reservation.builder()
                .id(1L)
                .table(table)
                .customer(customer)
                .reservationTime(futureDateTime)
                .endTime(futureDateTime.plusMinutes(120))
                .durationMinutes(120)
                .numGuests(2)
                .status(ReservationStatus.PENDING)
                .build();

        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));
        when(reservationRepository.save(any(Reservation.class))).thenReturn(reservation);

        ReservationResponseDTO result = reservationService.confirmReservation(1L);

        assertEquals(ReservationStatus.CONFIRMED, result.status());
        verify(reservationRepository).save(any(Reservation.class));
    }

    @Test
    @DisplayName("Should throw BusinessException when confirming non-pending reservation")
    void shouldNotConfirmNonPendingReservation() {
        Reservation reservation = Reservation.builder()
                .id(1L)
                .table(table)
                .customer(customer)
                .reservationTime(futureDateTime)
                .endTime(futureDateTime.plusMinutes(120))
                .durationMinutes(120)
                .numGuests(2)
                .status(ReservationStatus.CONFIRMED)
                .build();

        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));

        BusinessException exception = assertThrows(BusinessException.class, () -> reservationService.confirmReservation(1L));
        assertEquals("Only pending reservations can be confirmed", exception.getMessage());
    }

    @Test
    @DisplayName("Should complete reservation when status is CONFIRMED")
    void shouldCompleteConfirmedReservation() {
        Reservation reservation = Reservation.builder()
                .id(1L)
                .table(table)
                .customer(customer)
                .reservationTime(futureDateTime)
                .endTime(futureDateTime.plusMinutes(120))
                .durationMinutes(120)
                .numGuests(2)
                .status(ReservationStatus.CONFIRMED)
                .build();

        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));
        when(reservationRepository.save(any(Reservation.class))).thenReturn(reservation);

        ReservationResponseDTO result = reservationService.completeReservation(1L);

        assertEquals(ReservationStatus.COMPLETED, result.status());
    }

    @Test
    @DisplayName("Should throw BusinessException when completing non-confirmed reservation")
    void shouldNotCompleteNonConfirmedReservation() {
        Reservation reservation = Reservation.builder()
                .id(1L)
                .table(table)
                .customer(customer)
                .reservationTime(futureDateTime)
                .endTime(futureDateTime.plusMinutes(120))
                .durationMinutes(120)
                .numGuests(2)
                .status(ReservationStatus.PENDING)
                .build();

        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));

        BusinessException exception = assertThrows(BusinessException.class, () -> reservationService.completeReservation(1L));
        assertEquals("Only confirmed reservations can be completed", exception.getMessage());
    }

    @Test
    @DisplayName("Should mark no-show when status is CONFIRMED")
    void shouldMarkNoShowForConfirmedReservation() {
        Reservation reservation = Reservation.builder()
                .id(1L)
                .table(table)
                .customer(customer)
                .reservationTime(futureDateTime)
                .endTime(futureDateTime.plusMinutes(120))
                .durationMinutes(120)
                .numGuests(2)
                .status(ReservationStatus.CONFIRMED)
                .build();

        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));
        when(reservationRepository.save(any(Reservation.class))).thenReturn(reservation);

        ReservationResponseDTO result = reservationService.markNoShow(1L);

        assertEquals(ReservationStatus.NO_SHOW, result.status());
    }

    @Test
    @DisplayName("Should throw BusinessException when marking no-show for non-confirmed reservation")
    void shouldNotMarkNoShowForNonConfirmedReservation() {
        Reservation reservation = Reservation.builder()
                .id(1L)
                .table(table)
                .customer(customer)
                .reservationTime(futureDateTime)
                .endTime(futureDateTime.plusMinutes(120))
                .durationMinutes(120)
                .numGuests(2)
                .status(ReservationStatus.PENDING)
                .build();

        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));

        BusinessException exception = assertThrows(BusinessException.class, () -> reservationService.markNoShow(1L));
        assertEquals("Only confirmed reservations can be marked as no-show", exception.getMessage());
    }
}

