package com.restaurant.reservationapi.service;

import com.restaurant.reservationapi.dto.request.CreateReservationRequest;
import com.restaurant.reservationapi.dto.response.ReservationResponse;
import com.restaurant.reservationapi.exception.ConflictException;
import com.restaurant.reservationapi.exception.ResourceNotFoundException;
import com.restaurant.reservationapi.exception.ValidationException;
import com.restaurant.reservationapi.model.*;
import com.restaurant.reservationapi.repository.CustomerRepository;
import com.restaurant.reservationapi.repository.DiningTableRepository;
import com.restaurant.reservationapi.repository.ReservationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@SuppressWarnings("nullness")
class ReservationServiceTest {

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private DiningTableRepository diningTableRepository;

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private ReservationService reservationService;

    private DiningTable table;
    private Customer customer;
    private Restaurant restaurant;

    @BeforeEach
    void setUp() {
        restaurant = new Restaurant();
        restaurant.setId(1L);
        restaurant.setName("Test Restaurant");
        restaurant.setOpeningTime(LocalTime.of(12, 0));
        restaurant.setClosingTime(LocalTime.of(22, 0));

        table = new DiningTable();
        table.setId(1L);
        table.setTableNumber(1);
        table.setCapacity(4);
        table.setRestaurant(restaurant);

        customer = new Customer();
        customer.setId(1L);
        customer.setName("John Doe");
        customer.setEmail("john@example.com");
    }

    @Test
    void shouldCreateReservationSuccessfully() {
        // Given
        CreateReservationRequest request = new CreateReservationRequest();
        request.setTableId(1L);
        request.setCustomerId(1L);
        request.setDate(LocalDate.now().plusDays(1));
        request.setTime(LocalTime.of(14, 0));
        request.setGuests(3);

        when(diningTableRepository.findById(1L)).thenReturn(Optional.of(table));
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(reservationRepository.findConflicts(any(), any(), any(), any())).thenReturn(new ArrayList<>());
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(i -> {
            Reservation r = i.getArgument(0);
            r.setStatus(ReservationStatus.PENDING);
            return r;
        });

        // When
        ReservationResponse response = reservationService.create(request);

        // Then
        assertNotNull(response);
        assertEquals(1L, response.getTableId());
        assertEquals(1L, response.getCustomerId());
        assertEquals(3, response.getGuests());
        verify(reservationRepository).save(any(Reservation.class));
    }

    @Test
    void shouldThrowExceptionWhenTableNotFound() {
        // Given
        CreateReservationRequest request = new CreateReservationRequest();
        request.setTableId(999L);
        request.setCustomerId(1L);
        request.setDate(LocalDate.now().plusDays(1));
        request.setTime(LocalTime.of(14, 0));
        request.setGuests(2);

        when(diningTableRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(ResourceNotFoundException.class, () -> {
            reservationService.create(request);
        });
        verify(reservationRepository, never()).save(any());
    }

    @Test
    void shouldThrowExceptionWhenCustomerNotFound() {
        // Given
        CreateReservationRequest request = new CreateReservationRequest();
        request.setTableId(1L);
        request.setCustomerId(999L);
        request.setDate(LocalDate.now().plusDays(1));
        request.setTime(LocalTime.of(14, 0));
        request.setGuests(2);

        when(diningTableRepository.findById(1L)).thenReturn(Optional.of(table));
        when(customerRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(ResourceNotFoundException.class, () -> {
            reservationService.create(request);
        });
        verify(reservationRepository, never()).save(any());
    }

    @Test
    void shouldThrowExceptionWhenBookingInPast() {
        // Given
        CreateReservationRequest request = new CreateReservationRequest();
        request.setTableId(1L);
        request.setCustomerId(1L);
        request.setDate(LocalDate.now().minusDays(1));
        request.setTime(LocalTime.of(14, 0));
        request.setGuests(2);

        when(diningTableRepository.findById(1L)).thenReturn(Optional.of(table));
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));

        // When & Then
        ValidationException exception = assertThrows(ValidationException.class, () -> {
            reservationService.create(request);
        });
        assertEquals("Cannot book in the past", exception.getMessage());
        verify(reservationRepository, never()).save(any());
    }

    @Test
    void shouldThrowExceptionWhenExceedingCapacity() {
        // Given
        CreateReservationRequest request = new CreateReservationRequest();
        request.setTableId(1L);
        request.setCustomerId(1L);
        request.setDate(LocalDate.now().plusDays(1));
        request.setTime(LocalTime.of(14, 0));
        request.setGuests(10);

        when(diningTableRepository.findById(1L)).thenReturn(Optional.of(table));
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));

        // When & Then
        ValidationException exception = assertThrows(ValidationException.class, () -> {
            reservationService.create(request);
        });
        assertEquals("Guests exceed table capacity", exception.getMessage());
        verify(reservationRepository, never()).save(any());
    }

    @Test
    void shouldThrowExceptionWhenBookingOutsideOpeningHours() {
        // Given
        CreateReservationRequest request = new CreateReservationRequest();
        request.setTableId(1L);
        request.setCustomerId(1L);
        request.setDate(LocalDate.now().plusDays(1));
        request.setTime(LocalTime.of(10, 0));
        request.setGuests(2);

        when(diningTableRepository.findById(1L)).thenReturn(Optional.of(table));
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));

        // When & Then
        ValidationException exception = assertThrows(ValidationException.class, () -> {
            reservationService.create(request);
        });
        assertEquals("Booking outside opening hours", exception.getMessage());
        verify(reservationRepository, never()).save(any());
    }

    @Test
    void shouldThrowExceptionWhenTableAlreadyBooked() {
        // Given
        CreateReservationRequest request = new CreateReservationRequest();
        request.setTableId(1L);
        request.setCustomerId(1L);
        request.setDate(LocalDate.now().plusDays(1));
        request.setTime(LocalTime.of(14, 0));
        request.setGuests(2);

        Reservation existingReservation = new Reservation();
        existingReservation.setStatus(ReservationStatus.CONFIRMED);

        when(diningTableRepository.findById(1L)).thenReturn(Optional.of(table));
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(reservationRepository.findConflicts(any(), any(), any(), any()))
                .thenReturn(List.of(existingReservation));

        // When & Then
        ConflictException exception = assertThrows(ConflictException.class, () -> {
            reservationService.create(request);
        });
        assertEquals("Table already booked for this time", exception.getMessage());
        verify(reservationRepository, never()).save(any());
    }

    @Test
    void shouldCancelReservationSuccessfully() {
        // Given
        Reservation reservation = new Reservation();
        reservation.setStatus(ReservationStatus.CONFIRMED);
        reservation.setTable(table);
        reservation.setCustomer(customer);

        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));

        // When
        ReservationResponse response = reservationService.cancel(1L);

        // Then
        assertNotNull(response);
        assertEquals(ReservationStatus.CANCELLED, reservation.getStatus());
    }

    @Test
    void shouldThrowExceptionWhenCancellingCompletedReservation() {
        // Given
        Reservation reservation = new Reservation();
        reservation.setStatus(ReservationStatus.COMPLETED);
        reservation.setTable(table);
        reservation.setCustomer(customer);

        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));

        // When & Then
        ConflictException exception = assertThrows(ConflictException.class, () -> {
            reservationService.cancel(1L);
        });
        assertEquals("Cannot cancel a completed reservation", exception.getMessage());
    }

    @Test
    void shouldConfirmReservationSuccessfully() {
        // Given
        Reservation reservation = new Reservation();
        reservation.setStatus(ReservationStatus.PENDING);
        reservation.setTable(table);
        reservation.setCustomer(customer);

        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));

        // When
        ReservationResponse response = reservationService.confirm(1L);

        // Then
        assertNotNull(response);
        assertEquals(ReservationStatus.CONFIRMED, reservation.getStatus());
    }

    @Test
    void shouldNotConfirmCompletedReservation() {
        Reservation reservation = new Reservation();
        reservation.setStatus(ReservationStatus.COMPLETED);
        reservation.setTable(table);
        reservation.setCustomer(customer);
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));
        ConflictException ex = assertThrows(ConflictException.class, () -> reservationService.confirm(1L));
        assertEquals("Cannot confirm a completed reservation", ex.getMessage());
    }

    @Test
    void shouldNotCompletePendingReservation() {
        Reservation reservation = new Reservation();
        reservation.setStatus(ReservationStatus.PENDING);
        reservation.setTable(table);
        reservation.setCustomer(customer);
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));
        ConflictException ex = assertThrows(ConflictException.class, () -> reservationService.complete(1L));
        assertEquals("Only confirmed reservations can be completed", ex.getMessage());
    }

}
