package com.restaurant.service;

import com.restaurant.dto.request.CreateReservationRequest;
import com.restaurant.dto.response.ReservationResponse;
import com.restaurant.exception.ConflictException;
import com.restaurant.exception.ValidationException;
import com.restaurant.model.*;
import com.restaurant.repository.ReservationRepository;
import com.restaurant.repository.TableRepository;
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
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private TableRepository tableRepository;

    @Mock
    private CustomerService customerService;

    @InjectMocks
    private ReservationService reservationService;

    private Restaurant restaurant;
    private RestaurantTable table;
    private Customer customer;
    private CreateReservationRequest validRequest;

    @BeforeEach
    void setUp() {
        restaurant = new Restaurant("Test Restaurant", "123 Test St", "123456789",
                LocalTime.of(10, 0), LocalTime.of(22, 0));
        restaurant.setId(1L);

        table = new RestaurantTable(1, 4);
        table.setId(1L);
        table.setRestaurant(restaurant);

        customer = new Customer("John Doe", "john@example.com", "13800138000");
        customer.setId(1L);

        validRequest = new CreateReservationRequest();
        validRequest.setTableId(1L);
        validRequest.setCustomerId(1L);
        validRequest.setReservationDate(LocalDate.now().plusDays(1));
        validRequest.setTimeSlot(LocalTime.of(12, 0));
        validRequest.setNumberOfGuests(2);
    }

    @Test
    void shouldCreateReservationSuccessfully() {
        when(tableRepository.findById(1L)).thenReturn(Optional.of(table));
        when(customerService.getCustomerEntity(1L)).thenReturn(customer);
        when(reservationRepository.findConflictingReservations(anyLong(), any(), any(), anyList()))
                .thenReturn(Collections.emptyList());
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(invocation -> {
            Reservation r = invocation.getArgument(0);
            r.setId(1L);
            return r;
        });

        ReservationResponse response = reservationService.createReservation(validRequest);

        assertNotNull(response);
        assertEquals(ReservationStatus.PENDING, response.getStatus());
        verify(reservationRepository).save(any(Reservation.class));
    }

    @Test
    void shouldThrowExceptionWhenDoubleBooking() {
        Reservation existingReservation = new Reservation();
        existingReservation.setId(1L);

        when(tableRepository.findById(1L)).thenReturn(Optional.of(table));
        when(customerService.getCustomerEntity(1L)).thenReturn(customer);
        when(reservationRepository.findConflictingReservations(anyLong(), any(), any(), anyList()))
                .thenReturn(List.of(existingReservation));

        ConflictException exception = assertThrows(ConflictException.class,
                () -> reservationService.createReservation(validRequest));

        assertEquals("Table is already booked for this time slot", exception.getMessage());
    }

    @Test
    void shouldThrowExceptionWhenCapacityExceeded() {
        validRequest.setNumberOfGuests(10);

        when(tableRepository.findById(1L)).thenReturn(Optional.of(table));
        when(customerService.getCustomerEntity(1L)).thenReturn(customer);

        ValidationException exception = assertThrows(ValidationException.class,
                () -> reservationService.createReservation(validRequest));

        assertTrue(exception.getMessage().contains("exceeds table capacity"));
    }

    @Test
    void shouldThrowExceptionWhenOutsideOpeningHours() {
        validRequest.setTimeSlot(LocalTime.of(8, 0));

        when(tableRepository.findById(1L)).thenReturn(Optional.of(table));
        when(customerService.getCustomerEntity(1L)).thenReturn(customer);

        ValidationException exception = assertThrows(ValidationException.class,
                () -> reservationService.createReservation(validRequest));

        assertTrue(exception.getMessage().contains("outside restaurant hours"));
    }

    @Test
    void shouldCancelPendingReservation() {
        Reservation reservation = new Reservation();
        reservation.setId(1L);
        reservation.setTable(table);
        reservation.setCustomer(customer);
        reservation.setStatus(ReservationStatus.PENDING);
        reservation.setReservationDate(LocalDate.now().plusDays(1));
        reservation.setTimeSlot(LocalTime.of(12, 0));
        reservation.setNumberOfGuests(2);

        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));
        when(reservationRepository.save(any(Reservation.class))).thenReturn(reservation);

        ReservationResponse response = reservationService.cancelReservation(1L);

        assertEquals(ReservationStatus.CANCELLED, response.getStatus());
    }

    @Test
    void shouldThrowExceptionWhenCancellingCompletedReservation() {
        Reservation reservation = new Reservation();
        reservation.setId(1L);
        reservation.setStatus(ReservationStatus.COMPLETED);

        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));

        ConflictException exception = assertThrows(ConflictException.class,
                () -> reservationService.cancelReservation(1L));

        assertEquals("Cannot cancel a completed reservation", exception.getMessage());
    }

    @Test
    void shouldThrowExceptionWhenCancellingAlreadyCancelledReservation() {
        Reservation reservation = new Reservation();
        reservation.setId(1L);
        reservation.setStatus(ReservationStatus.CANCELLED);

        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));

        ConflictException exception = assertThrows(ConflictException.class,
                () -> reservationService.cancelReservation(1L));

        assertEquals("Reservation is already cancelled", exception.getMessage());
    }
}
