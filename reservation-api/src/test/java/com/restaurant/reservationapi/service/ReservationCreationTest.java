package com.restaurant.reservationapi.service;

import com.restaurant.reservationapi.dto.request.CreateReservationRequest;
import com.restaurant.reservationapi.dto.response.ReservationResponse;
import com.restaurant.reservationapi.model.*;
import com.restaurant.reservationapi.repository.ReservationRepository;
import com.restaurant.reservationapi.repository.RestaurantTableRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

/**
 * Test class for Reservation Creation functionality
 * Tests the successful creation of reservations and related scenarios
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Reservation Creation Tests")
class ReservationCreationTest {

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private RestaurantTableRepository tableRepository;

    @Mock
    private CustomerService customerService;

    @InjectMocks
    private ReservationService reservationService;

    private Restaurant restaurant;
    private RestaurantTable table;
    private Customer customer;
    private User user;
    private CreateReservationRequest validRequest;

    @BeforeEach
    void setUp() {
        // Setup user
        user = new User();
        user.setId(1L);
        user.setUsername("testuser");
        user.setRole(Role.USER);

        // Setup restaurant
        restaurant = new Restaurant();
        restaurant.setId(1L);
        restaurant.setName("Test Restaurant");
        restaurant.setOpeningTime(LocalTime.of(11, 0));
        restaurant.setClosingTime(LocalTime.of(22, 0));

        // Setup table
        table = new RestaurantTable();
        table.setId(1L);
        table.setTableNumber(1);
        table.setCapacity(4);
        table.setRestaurant(restaurant);

        // Setup customer linked to user
        customer = new Customer();
        customer.setId(1L);
        customer.setFirstName("John");
        customer.setLastName("Doe");
        customer.setEmail("john@example.com");
        customer.setUser(user);

        // Setup valid request
        validRequest = new CreateReservationRequest();
        validRequest.setRestaurantId(1L);
        validRequest.setTableId(1L);
        validRequest.setCustomerId(1L);
        validRequest.setReservationTime(LocalDateTime.now().plusDays(1).withHour(18).withMinute(0));
        validRequest.setNumberOfGuests(2);
    }

    @AfterEach
    void tearDown() {
        // Clear security context after each test
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("Should create reservation successfully")
    void shouldCreateReservationSuccessfully() {
        // Arrange
        when(tableRepository.findById(1L)).thenReturn(Optional.of(table));
        when(customerService.findCustomerOrThrow(1L)).thenReturn(customer);
        when(reservationRepository.findConflictingReservations(anyLong(), any(), any()))
                .thenReturn(Collections.emptyList());
        
        Reservation savedReservation = new Reservation();
        savedReservation.setId(1L);
        savedReservation.setTable(table);
        savedReservation.setCustomer(customer);
        savedReservation.setReservationTime(validRequest.getReservationTime());
        savedReservation.setNumberOfGuests(validRequest.getNumberOfGuests());
        savedReservation.setStatus(ReservationStatus.PENDING);
        
        when(reservationRepository.save(any(Reservation.class))).thenReturn(savedReservation);

        // Act
        ReservationResponse response = reservationService.createReservation(validRequest);

        // Assert
        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals(ReservationStatus.PENDING, response.getStatus());
        assertEquals(2, response.getNumberOfGuests());
        assertEquals("Test Restaurant", response.getRestaurantName());
        
        verify(reservationRepository, times(1)).save(any(Reservation.class));
    }

    @Test
    @DisplayName("Should create reservation with minimum guests")
    void shouldCreateReservationWithMinimumGuests() {
        // Arrange
        validRequest.setNumberOfGuests(1);
        when(tableRepository.findById(1L)).thenReturn(Optional.of(table));
        when(customerService.findCustomerOrThrow(1L)).thenReturn(customer);
        when(reservationRepository.findConflictingReservations(anyLong(), any(), any()))
                .thenReturn(Collections.emptyList());
        
        Reservation savedReservation = new Reservation();
        savedReservation.setId(1L);
        savedReservation.setTable(table);
        savedReservation.setCustomer(customer);
        savedReservation.setReservationTime(validRequest.getReservationTime());
        savedReservation.setNumberOfGuests(1);
        savedReservation.setStatus(ReservationStatus.PENDING);
        
        when(reservationRepository.save(any(Reservation.class))).thenReturn(savedReservation);

        // Act
        ReservationResponse response = reservationService.createReservation(validRequest);

        // Assert
        assertNotNull(response);
        assertEquals(1, response.getNumberOfGuests());
        verify(reservationRepository, times(1)).save(any(Reservation.class));
    }

    @Test
    @DisplayName("Should create reservation at table capacity")
    void shouldCreateReservationAtTableCapacity() {
        // Arrange
        validRequest.setNumberOfGuests(4); // Exactly at capacity
        when(tableRepository.findById(1L)).thenReturn(Optional.of(table));
        when(customerService.findCustomerOrThrow(1L)).thenReturn(customer);
        when(reservationRepository.findConflictingReservations(anyLong(), any(), any()))
                .thenReturn(Collections.emptyList());
        
        Reservation savedReservation = new Reservation();
        savedReservation.setId(1L);
        savedReservation.setTable(table);
        savedReservation.setCustomer(customer);
        savedReservation.setReservationTime(validRequest.getReservationTime());
        savedReservation.setNumberOfGuests(4);
        savedReservation.setStatus(ReservationStatus.PENDING);
        
        when(reservationRepository.save(any(Reservation.class))).thenReturn(savedReservation);

        // Act
        ReservationResponse response = reservationService.createReservation(validRequest);

        // Assert
        assertNotNull(response);
        assertEquals(4, response.getNumberOfGuests());
        verify(reservationRepository, times(1)).save(any(Reservation.class));
    }

    @Test
    @DisplayName("Should create reservation at opening time")
    void shouldCreateReservationAtOpeningTime() {
        // Arrange
        validRequest.setReservationTime(LocalDateTime.now().plusDays(1).withHour(11).withMinute(0));
        when(tableRepository.findById(1L)).thenReturn(Optional.of(table));
        when(customerService.findCustomerOrThrow(1L)).thenReturn(customer);
        when(reservationRepository.findConflictingReservations(anyLong(), any(), any()))
                .thenReturn(Collections.emptyList());
        
        Reservation savedReservation = new Reservation();
        savedReservation.setId(1L);
        savedReservation.setTable(table);
        savedReservation.setCustomer(customer);
        savedReservation.setReservationTime(validRequest.getReservationTime());
        savedReservation.setNumberOfGuests(validRequest.getNumberOfGuests());
        savedReservation.setStatus(ReservationStatus.PENDING);
        
        when(reservationRepository.save(any(Reservation.class))).thenReturn(savedReservation);

        // Act
        ReservationResponse response = reservationService.createReservation(validRequest);

        // Assert
        assertNotNull(response);
        verify(reservationRepository, times(1)).save(any(Reservation.class));
    }
}
