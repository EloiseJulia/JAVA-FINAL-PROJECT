package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.CreateReservationRequest;
import com.restaurant.reservation_api.exception.ConflictException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.model.*;
import com.restaurant.reservation_api.repository.DiningTableRepository;
import com.restaurant.reservation_api.repository.ReservationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock
    private ReservationRepository reservationRepository;
    @Mock
    private DiningTableRepository diningTableRepository;
    @Mock
    private CustomerService customerService;
    @Mock
    private RestaurantService restaurantService; // not directly used but required by constructor

    @InjectMocks
    private ReservationService reservationService;

    private Restaurant restaurant;
    private DiningTable table;
    private Customer customer;

    @BeforeEach
    void setup() {
        restaurant = new Restaurant();
        restaurant.setOpenTime(LocalTime.of(12, 0));
        restaurant.setCloseTime(LocalTime.of(22, 0));

        table = new DiningTable();
        table.setCapacity(4);
        table.setTableNumber(1);
        table.setRestaurant(restaurant);

        customer = new Customer();
        customer.setName("Alice");
        customer.setEmail("alice@example.com");
    }

    private CreateReservationRequest buildRequest(LocalDateTime time, int guests) {
        CreateReservationRequest req = new CreateReservationRequest();
        req.setTableId(1L);
        req.setCustomerId(1L);
        req.setReservationTime(time);
        req.setGuests(guests);
        return req;
    }

    @Test
    void shouldCreateReservationSuccessfully() {
        LocalDateTime future = LocalDateTime.now().plusHours(3).withMinute(0).withSecond(0).withNano(0);
        when(diningTableRepository.findById(1L)).thenReturn(Optional.of(table));
        when(customerService.getById(1L)).thenReturn(customer);
        when(reservationRepository.findByTableAndStatusIn(eq(table), anyList())).thenReturn(List.of());
        when(reservationRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Reservation r = reservationService.create(buildRequest(future, 2));

        assertNotNull(r.getReservationTime());
        assertEquals(ReservationStatus.PENDING, r.getStatus());
        assertEquals(2, r.getGuests());
        verify(reservationRepository).save(any());
    }

    @Test
    void shouldRejectPastReservation() {
        LocalDateTime past = LocalDateTime.now().minusMinutes(5);

        ConflictException ex = assertThrows(ConflictException.class,
                () -> reservationService.create(buildRequest(past, 2)));
        assertTrue(ex.getMessage().toLowerCase().contains("past"));
    }

    @Test
    void shouldRejectOverCapacity() {
        LocalDateTime future = LocalDateTime.now().plusHours(2);
        when(diningTableRepository.findById(1L)).thenReturn(Optional.of(table));
        when(customerService.getById(1L)).thenReturn(customer);

        ConflictException ex = assertThrows(ConflictException.class,
                () -> reservationService.create(buildRequest(future, 5)));
        assertTrue(ex.getMessage().toLowerCase().contains("capacity"));
    }

    @Test
    void shouldRejectOutsideOpeningHours() {
        // Before open 12:00
        LocalDateTime future = LocalDateTime.now().plusDays(1).withHour(10).withMinute(0).withSecond(0).withNano(0);
        when(diningTableRepository.findById(1L)).thenReturn(Optional.of(table));
        when(customerService.getById(1L)).thenReturn(customer);

        ConflictException ex = assertThrows(ConflictException.class,
                () -> reservationService.create(buildRequest(future, 2)));
        assertTrue(ex.getMessage().toLowerCase().contains("outside"));
    }

    @Test
    void shouldRejectDoubleBookingOverlap() {
        LocalDateTime slotStart = LocalDateTime.now().plusHours(3).withMinute(0).withSecond(0).withNano(0);
        Reservation existing = new Reservation();
        existing.setTable(table);
        existing.setCustomer(customer);
        existing.setReservationTime(slotStart.plusMinutes(30)); // inside new slot
        existing.setStatus(ReservationStatus.PENDING);

        when(diningTableRepository.findById(1L)).thenReturn(Optional.of(table));
        when(customerService.getById(1L)).thenReturn(customer);
        when(reservationRepository.findByTableAndStatusIn(eq(table), anyList()))
                .thenReturn(List.of(existing));

        ConflictException ex = assertThrows(ConflictException.class,
                () -> reservationService.create(buildRequest(slotStart, 2)));
        assertTrue(ex.getMessage().toLowerCase().contains("booked"));
    }

    @Test
    void confirmShouldTransitionPendingToConfirmed() {
        Reservation pending = new Reservation();
        pending.setStatus(ReservationStatus.PENDING);
        pending.setTable(table);
        pending.setCustomer(customer);
        pending.setReservationTime(LocalDateTime.now().plusHours(5));

        when(reservationRepository.findById(10L)).thenReturn(Optional.of(pending));
        when(reservationRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Reservation updated = reservationService.confirm(10L);
        assertEquals(ReservationStatus.CONFIRMED, updated.getStatus());
    }

    @Test
    void confirmNonPendingShouldFail() {
        Reservation confirmed = new Reservation();
        confirmed.setStatus(ReservationStatus.CONFIRMED);
        confirmed.setTable(table);
        confirmed.setCustomer(customer);
        confirmed.setReservationTime(LocalDateTime.now().plusHours(5));

        when(reservationRepository.findById(11L)).thenReturn(Optional.of(confirmed));

        assertThrows(ConflictException.class, () -> reservationService.confirm(11L));
    }

    @Test
    void completeConfirmedShouldSucceed() {
        Reservation confirmed = new Reservation();
        confirmed.setStatus(ReservationStatus.CONFIRMED);
        confirmed.setTable(table);
        confirmed.setCustomer(customer);
        confirmed.setReservationTime(LocalDateTime.now().plusHours(5));
        when(reservationRepository.findById(12L)).thenReturn(Optional.of(confirmed));
        when(reservationRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Reservation updated = reservationService.complete(12L);
        assertEquals(ReservationStatus.COMPLETED, updated.getStatus());
    }

    @Test
    void completeNonConfirmedShouldFail() {
        Reservation pending = new Reservation();
        pending.setStatus(ReservationStatus.PENDING);
        pending.setTable(table);
        pending.setCustomer(customer);
        pending.setReservationTime(LocalDateTime.now().plusHours(5));
        when(reservationRepository.findById(13L)).thenReturn(Optional.of(pending));
        assertThrows(ConflictException.class, () -> reservationService.complete(13L));
    }

    @Test
    void cancelConfirmedShouldBecomeCancelled() {
        Reservation confirmed = new Reservation();
        confirmed.setStatus(ReservationStatus.CONFIRMED);
        confirmed.setTable(table);
        confirmed.setCustomer(customer);
        confirmed.setReservationTime(LocalDateTime.now().plusHours(5));
        when(reservationRepository.findById(14L)).thenReturn(Optional.of(confirmed));
        when(reservationRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        Reservation updated = reservationService.cancel(14L);
        assertEquals(ReservationStatus.CANCELLED, updated.getStatus());
    }

    @Test
    void cancelCompletedShouldFail() {
        Reservation completed = new Reservation();
        completed.setStatus(ReservationStatus.COMPLETED);
        completed.setTable(table);
        completed.setCustomer(customer);
        completed.setReservationTime(LocalDateTime.now().plusHours(5));
        when(reservationRepository.findById(15L)).thenReturn(Optional.of(completed));
        assertThrows(ConflictException.class, () -> reservationService.cancel(15L));
    }

    @Test
    void cancelAlreadyCancelledShouldReturnSame() {
        Reservation cancelled = new Reservation();
        cancelled.setStatus(ReservationStatus.CANCELLED);
        cancelled.setTable(table);
        cancelled.setCustomer(customer);
        cancelled.setReservationTime(LocalDateTime.now().plusHours(5));
        when(reservationRepository.findById(16L)).thenReturn(Optional.of(cancelled));
        Reservation unchanged = reservationService.cancel(16L);
        assertEquals(ReservationStatus.CANCELLED, unchanged.getStatus());
        verify(reservationRepository, never()).save(cancelled); // 没再保存
    }

    @Test
    void tableNotFoundShouldThrow() {
        when(diningTableRepository.findById(1L)).thenReturn(Optional.empty());
        LocalDateTime future = LocalDateTime.now().plusHours(2);
        assertThrows(ResourceNotFoundException.class, () -> reservationService.create(buildRequest(future, 2)));
    }
}
