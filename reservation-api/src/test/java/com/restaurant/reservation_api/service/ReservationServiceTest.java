package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.CreateReservationRequest;
import com.restaurant.reservation_api.exception.ConflictException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.exception.ValidationException;
import com.restaurant.reservation_api.model.Customer;
import com.restaurant.reservation_api.model.Reservation;
import com.restaurant.reservation_api.model.ReservationStatus;
import com.restaurant.reservation_api.model.Restaurant;
import com.restaurant.reservation_api.model.Table;
import com.restaurant.reservation_api.repository.CustomerRepository;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.repository.TableRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private TableRepository tableRepository;

    @InjectMocks
    private ReservationService reservationService;

    @Test
    void shouldCreateReservationSuccessfully() {
        Customer customer = new Customer("Alice", "alice@example.com", "+33 6 11 22 33 44");
        Restaurant restaurant = new Restaurant("Test", "Address", "123", LocalTime.of(12, 0), LocalTime.of(22, 0));
        Table table = new Table(1, 4, restaurant);
        LocalDateTime dateTime = LocalDateTime.now().plusDays(1).withHour(18).withMinute(0).withSecond(0).withNano(0);
        CreateReservationRequest request = new CreateReservationRequest(1L, 2L, dateTime, 4);

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(tableRepository.findById(2L)).thenReturn(Optional.of(table));
        when(reservationRepository.findOverlappingReservations(any(), any(), any(), any())).thenReturn(List.of());
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(invocation -> {
            Reservation saved = invocation.getArgument(0);
            saved.setId(10L);
            return saved;
        });

        var response = reservationService.createReservation(request);

        assertEquals(10L, response.id());
        assertEquals(1L, response.customerId());
        assertEquals(2L, response.tableId());
        assertEquals(ReservationStatus.PENDING, response.status());
        verify(reservationRepository).save(any(Reservation.class));
    }

    @Test
    void shouldThrowValidationExceptionWhenGuestsExceedCapacity() {
        Customer customer = new Customer("Bob", "bob@example.com", "+33 6 11 22 33 44");
        Restaurant restaurant = new Restaurant("Test", "Address", "123", LocalTime.of(12, 0), LocalTime.of(22, 0));
        Table table = new Table(1, 4, restaurant);
        LocalDateTime dateTime = LocalDateTime.now().plusDays(1).withHour(18).withMinute(0).withSecond(0).withNano(0);
        CreateReservationRequest request = new CreateReservationRequest(1L, 2L, dateTime, 6);

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(tableRepository.findById(2L)).thenReturn(Optional.of(table));

        assertThrows(ValidationException.class, () -> reservationService.createReservation(request));
    }

    @Test
    void shouldThrowConflictExceptionWhenTableAlreadyBooked() {
        Customer customer = new Customer("Charlie", "charlie@example.com", "+33 6 11 22 33 44");
        Restaurant restaurant = new Restaurant("Test", "Address", "123", LocalTime.of(12, 0), LocalTime.of(22, 0));
        Table table = new Table(1, 4, restaurant);
        LocalDateTime dateTime = LocalDateTime.now().plusDays(1).withHour(18).withMinute(0).withSecond(0).withNano(0);
        CreateReservationRequest request = new CreateReservationRequest(1L, 2L, dateTime, 2);

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(tableRepository.findById(2L)).thenReturn(Optional.of(table));
        when(reservationRepository.findOverlappingReservations(any(), any(), any(), any()))
                .thenReturn(List.of(new Reservation()));

        assertThrows(ConflictException.class, () -> reservationService.createReservation(request));
    }

    @Test
    void shouldCancelReservationSuccessfully() {
        Customer customer = new Customer("Dave", "dave@example.com", "+33 6 11 22 33 44");
        Restaurant restaurant = new Restaurant("Test", "Address", "123", LocalTime.of(12, 0), LocalTime.of(22, 0));
        Table table = new Table(1, 4, restaurant);
        Reservation reservation = new Reservation(customer, table, LocalDateTime.now().plusDays(1), 2);
        reservation.setId(5L);

        when(reservationRepository.findById(5L)).thenReturn(Optional.of(reservation));

        reservationService.cancelReservation(5L);

        assertEquals(ReservationStatus.CANCELLED, reservation.getStatus());
        verify(reservationRepository).save(reservation);
    }

    @Test
    void shouldThrowConflictWhenCancellingCompletedReservation() {
        Customer customer = new Customer("Eve", "eve@example.com", "+33 6 11 22 33 44");
        Restaurant restaurant = new Restaurant("Test", "Address", "123", LocalTime.of(12, 0), LocalTime.of(22, 0));
        Table table = new Table(1, 4, restaurant);
        Reservation reservation = new Reservation(customer, table, LocalDateTime.now().plusDays(1), 2);
        reservation.setId(6L);
        reservation.setStatus(ReservationStatus.COMPLETED);

        when(reservationRepository.findById(6L)).thenReturn(Optional.of(reservation));

        assertThrows(ConflictException.class, () -> reservationService.cancelReservation(6L));
    }

    @Test
    void shouldThrowResourceNotFoundWhenCustomerDoesNotExist() {
        LocalDateTime dateTime = LocalDateTime.now().plusDays(1).withHour(18).withMinute(0).withSecond(0).withNano(0);
        CreateReservationRequest request = new CreateReservationRequest(99L, 2L, dateTime, 2);

        when(customerRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> reservationService.createReservation(request));
    }
}
