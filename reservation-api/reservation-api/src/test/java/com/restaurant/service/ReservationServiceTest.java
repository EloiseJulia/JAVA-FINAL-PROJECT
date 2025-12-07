package com.restaurant.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.restaurant.dto.request.CreateReservationRequest;
import com.restaurant.exception.InvalidReservationException;
import com.restaurant.exception.ReservationConflictException;
import com.restaurant.model.Customer;
import com.restaurant.model.Reservation;
import com.restaurant.model.ReservationStatus;
import com.restaurant.model.RestaurantTable;
import com.restaurant.model.restaurant.Restaurant;
import com.restaurant.repository.CustomerRepository;
import com.restaurant.repository.ReservationRepository;
import com.restaurant.repository.TableRepository;

@ExtendWith(MockitoExtension.class)
public class ReservationServiceTest {

    @Mock
    private ReservationRepository reservationRepository;
    @Mock
    private CustomerRepository customerRepository;
    @Mock
    private TableRepository tableRepository;

    @InjectMocks
    private ReservationService reservationService;

    private Customer customer;
    private Restaurant restaurant;
    private RestaurantTable table;

    @BeforeEach
    void setup() {
        customer = new Customer(1L, "John Doe", "john@example.com", "123456789");
        restaurant = new Restaurant("Test R", null, "010-12345678", LocalTime.of(9, 0), LocalTime.of(22, 0));
        table = new RestaurantTable(1, 4, restaurant);
        table.setId(1L);
    }

    private CreateReservationRequest buildRequest(LocalDate date, String start, String end, int guests) {
        CreateReservationRequest req = new CreateReservationRequest();
        req.setCustomerId(1L);
        req.setTableId(1L);
        req.setReservationDate(date);
        req.setStartTime(LocalTime.parse(start));
        req.setEndTime(LocalTime.parse(end));
        req.setNumberOfGuests(guests);
        return req;
    }

    @Test
    void createReservation_success() {
        LocalDate future = LocalDate.now().plusDays(1);
        CreateReservationRequest req = buildRequest(future, "18:00:00", "20:00:00", 4);

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(tableRepository.findById(1L)).thenReturn(Optional.of(table));
        when(reservationRepository.findByRestaurantTableIdAndReservationDate(1L, future))
                .thenReturn(Collections.emptyList());
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(inv -> inv.getArgument(0));

        Reservation saved = reservationService.createReservation(req);
        assertNotNull(saved.getId(), "when saving a reservation, an ID should be generated");
        assertEquals(ReservationStatus.PENDING, saved.getStatus());
        assertEquals(LocalTime.parse("18:00:00"), saved.getStartTime());
        assertEquals(LocalTime.parse("20:00:00"), saved.getEndTime());
        assertNotNull(saved.getCreatedAt());
        assertNotNull(saved.getUpdatedAt());
        assertEquals(saved.getCreatedAt(), saved.getUpdatedAt());
    }

    @Test
    void createReservation_exceedsCapacity_throwsInvalidReservationException() {
        LocalDate future = LocalDate.now().plusDays(1);
        CreateReservationRequest req = buildRequest(future, "18:00:00", "20:00:00", 5); // capacity=4

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(tableRepository.findById(1L)).thenReturn(Optional.of(table));

        assertThrows(InvalidReservationException.class, () -> reservationService.createReservation(req));
    }

    @Test
    void createReservation_pastDate_throwsInvalidReservationException() {
        LocalDate past = LocalDate.now().minusDays(1);
        CreateReservationRequest req = buildRequest(past, "18:00:00", "20:00:00", 4);

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(tableRepository.findById(1L)).thenReturn(Optional.of(table));

        assertThrows(InvalidReservationException.class, () -> reservationService.createReservation(req));
    }

    @Test
    void createReservation_outsideOperatingHours_throwsInvalidReservationException() {
        LocalDate future = LocalDate.now().plusDays(1);
        // start before opening
        CreateReservationRequest req = buildRequest(future, "08:00:00", "10:00:00", 4);

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(tableRepository.findById(1L)).thenReturn(Optional.of(table));

        assertThrows(InvalidReservationException.class, () -> reservationService.createReservation(req));
    }

    @Test
    void createReservation_doubleBooking_throwsReservationConflictException() {
        LocalDate future = LocalDate.now().plusDays(1);
        CreateReservationRequest req = buildRequest(future, "18:00:00", "20:00:00", 4);

        Reservation existing = new Reservation();
        existing.setStartTime(LocalTime.parse("19:00:00"));
        existing.setEndTime(LocalTime.parse("21:00:00"));

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(tableRepository.findById(1L)).thenReturn(Optional.of(table));
        when(reservationRepository.findByRestaurantTableIdAndReservationDate(1L, future))
                .thenReturn(List.of(existing));

        assertThrows(ReservationConflictException.class, () -> reservationService.createReservation(req));
    }

    @Test
    void cancelReservation_onlyPendingOrConfirmedAllowed() {
        // Pending can be cancelled
        Reservation pending = new Reservation();
        pending.setId(100L);
        pending.setStatus(ReservationStatus.PENDING);

        when(reservationRepository.findById(100L)).thenReturn(Optional.of(pending));
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(inv -> inv.getArgument(0));

        Reservation cancelled = reservationService.cancelReservation(100L);
        assertEquals(ReservationStatus.CANCELLED, cancelled.getStatus());

        // Already CANCELLED cannot be cancelled again
        Reservation alreadyCancelled = new Reservation();
        alreadyCancelled.setId(101L);
        alreadyCancelled.setStatus(ReservationStatus.CANCELLED);
        when(reservationRepository.findById(101L)).thenReturn(Optional.of(alreadyCancelled));

        assertThrows(InvalidReservationException.class, () -> reservationService.cancelReservation(101L));
    }
}
