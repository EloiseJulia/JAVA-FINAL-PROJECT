package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.exception.ConflictException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.model.*;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.repository.TableRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private TableRepository tableRepository;

    @Mock
    private CustomerService customerService;

    @Mock
    private RestaurantService restaurantService;

    @InjectMocks
    private ReservationService reservationService;

    private Restaurant restaurant;
    private Table table;
    private Customer customer;
    private Reservation reservation;

    @BeforeEach
    void setUp() {
        // Setup Restaurant
        restaurant = new Restaurant();
        restaurant.setId(1L);
        restaurant.setOpeningTime(LocalTime.of(10, 0));
        restaurant.setClosingTime(LocalTime.of(22, 0));

        // Setup Table
        table = new Table();
        table.setId(1L);
        table.setCapacity(4);
        table.setRestaurant(restaurant);

        // Setup Customer
        customer = new Customer();
        customer.setId(1L);
        customer.setName("Test Customer");

        // Setup Reservation Request
        reservation = new Reservation();
        reservation.setReservationDateTime(LocalDateTime.now().plusDays(1).withHour(18).withMinute(0)); // Tomorrow
                                                                                                        // 18:00
        reservation.setNumberOfGuests(2);
        reservation.setTable(table);
        reservation.setCustomer(customer);
    }

    @Test
    void createReservation_Success() {
        // Arrange
        when(tableRepository.findById(1L)).thenReturn(Optional.of(table));
        when(customerService.getCustomerById(1L)).thenReturn(customer);
        when(reservationRepository.findReservationsByTableIdActive(1L)).thenReturn(Collections.emptyList());
        when(reservationRepository.save(any(Reservation.class))).thenReturn(reservation);

        // Act
        Reservation created = reservationService.createReservation(reservation);

        // Assert
        assertNotNull(created);
        assertEquals(ReservationStatus.PENDING, created.getStatus());
        verify(reservationRepository).save(any(Reservation.class));
    }

    @Test
    void createReservation_Conflict_DoubleBooking() {
        // Arrange
        when(tableRepository.findById(1L)).thenReturn(Optional.of(table));
        when(customerService.getCustomerById(1L)).thenReturn(customer);

        // Simulate existing reservation at the same time
        Reservation existing = new Reservation();
        existing.setReservationDateTime(reservation.getReservationDateTime());
        when(reservationRepository.findReservationsByTableIdActive(1L)).thenReturn(Collections.singletonList(existing));

        // Act & Assert
        assertThrows(ConflictException.class, () -> reservationService.createReservation(reservation));
    }

    @Test
    void createReservation_Conflict_OutsideHours() {
        // Arrange
        when(tableRepository.findById(1L)).thenReturn(Optional.of(table));
        when(customerService.getCustomerById(1L)).thenReturn(customer);

        // Set time to 09:00 (Before opening 10:00)
        reservation.setReservationDateTime(reservation.getReservationDateTime().withHour(9).withMinute(0));

        // Act & Assert
        ConflictException exception = assertThrows(ConflictException.class,
                () -> reservationService.createReservation(reservation));
        assertTrue(exception.getMessage().contains("operating hours"));
    }

    @Test
    void createReservation_Conflict_CapacityExceeded() {
        // Arrange
        when(tableRepository.findById(1L)).thenReturn(Optional.of(table));
        when(customerService.getCustomerById(1L)).thenReturn(customer);

        // Set guests to 10 (Capacity is 4)
        reservation.setNumberOfGuests(10);

        // Act & Assert
        ConflictException exception = assertThrows(ConflictException.class,
                () -> reservationService.createReservation(reservation));
        assertTrue(exception.getMessage().contains("exceeds table capacity"));
    }

    @Test
    void getReservation_NotFound() {
        // Arrange
        when(reservationRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> reservationService.getReservationById(999L));
    }
}
