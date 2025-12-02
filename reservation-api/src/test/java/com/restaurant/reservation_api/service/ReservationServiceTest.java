package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.CreateReservationRequest;
import com.restaurant.reservation_api.exception.ConflictException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.exception.ValidationException;
import com.restaurant.reservation_api.model.entity.Customer;
import com.restaurant.reservation_api.model.entity.Reservation;
import com.restaurant.reservation_api.model.entity.Restaurant;
import com.restaurant.reservation_api.model.entity.Table;
import com.restaurant.reservation_api.model.enums.ReservationStatus;
import com.restaurant.reservation_api.repository.ReservationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.time.LocalTime;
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
    private CustomerService customerService;

    @Mock
    private RestaurantService restaurantService;

    @Mock
    private TableService tableService;

    @Mock
    private AvailabilityService availabilityService;

    @InjectMocks
    private ReservationService reservationService;

    private Customer customer;
    private Restaurant restaurant;
    private Table table;
    private CreateReservationRequest request;

    @BeforeEach
    void setUp() {
        customer = new Customer();
        customer.setId(1L);
        customer.setName("John Doe");

        restaurant = new Restaurant();
        restaurant.setId(1L);
        restaurant.setName("Test Restaurant");
        restaurant.setOpeningTime(LocalTime.of(12, 0));
        restaurant.setClosingTime(LocalTime.of(22, 0));

        table = new Table();
        table.setId(1L);
        table.setCapacity(4);
        table.setRestaurant(restaurant);

        request = new CreateReservationRequest(
                1L,
                LocalDateTime.now().plusDays(1).withHour(14),
                2,
                1L
        );
    }

    @Test
    void createReservation_success() {
        when(customerService.getCustomerEntity(1L)).thenReturn(customer);
        when(restaurantService.getRestaurantEntity(1L)).thenReturn(restaurant);
        when(tableService.findAvailableTablesForReservation(1L, request.reservationDateTime(), 2))
                .thenReturn(List.of(table));
        when(availabilityService.checkTableAvailability(table, request.reservationDateTime(), 2))
                .thenReturn(true);
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(invocation -> {
            Reservation r = invocation.getArgument(0);
            r.setId(1L);
            return r;
        });

        var response = reservationService.createReservation(request);

        assertNotNull(response);
        assertEquals(ReservationStatus.PENDING, response.status());
        verify(reservationRepository).save(any(Reservation.class));
    }

    @Test
    void createReservation_throwsException_whenPastDate() {
        CreateReservationRequest pastRequest = new CreateReservationRequest(
                1L,
                LocalDateTime.now().minusDays(1),
                2,
                1L
        );

        assertThrows(ValidationException.class, () -> reservationService.createReservation(pastRequest));
        verify(reservationRepository, never()).save(any());
    }

    @Test
    void createReservation_throwsException_whenExceedsCapacity() {
        when(customerService.getCustomerEntity(1L)).thenReturn(customer);
        when(restaurantService.getRestaurantEntity(1L)).thenReturn(restaurant);
        // No tables with capacity >= 10, so return empty list
        when(tableService.findAvailableTablesForReservation(1L, request.reservationDateTime(), 10))
                .thenReturn(List.of());

        CreateReservationRequest largeRequest = new CreateReservationRequest(
                1L,
                request.reservationDateTime(),
                10,
                1L
        );

        assertThrows(ValidationException.class, () -> reservationService.createReservation(largeRequest));
    }

    @Test
    void createReservation_throwsException_whenDoubleBooking() {
        when(customerService.getCustomerEntity(1L)).thenReturn(customer);
        when(restaurantService.getRestaurantEntity(1L)).thenReturn(restaurant);
        when(tableService.findAvailableTablesForReservation(1L, request.reservationDateTime(), 2))
                .thenReturn(List.of(table));
        when(availabilityService.checkTableAvailability(table, request.reservationDateTime(), 2))
                .thenReturn(false);

        assertThrows(ConflictException.class, () -> reservationService.createReservation(request));
    }

    @Test
    void cancelReservation_success() {
        Reservation reservation = new Reservation();
        reservation.setId(1L);
        reservation.setStatus(ReservationStatus.PENDING);
        reservation.setCustomer(customer);
        reservation.setTable(table);

        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));
        when(reservationRepository.save(reservation)).thenReturn(reservation);

        var response = reservationService.cancelReservation(1L);

        assertEquals(ReservationStatus.CANCELLED, response.status());
        verify(reservationRepository).save(reservation);
    }

    @Test
    void cancelReservation_throwsException_whenAlreadyCompleted() {
        Reservation reservation = new Reservation();
        reservation.setId(1L);
        reservation.setStatus(ReservationStatus.COMPLETED);

        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));

        assertThrows(ConflictException.class, () -> reservationService.cancelReservation(1L));
        verify(reservationRepository, never()).save(any());
    }

    @Test
    void getReservationById_throwsException_whenNotFound() {
        when(reservationRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> reservationService.getReservationById(999L));
    }
}

