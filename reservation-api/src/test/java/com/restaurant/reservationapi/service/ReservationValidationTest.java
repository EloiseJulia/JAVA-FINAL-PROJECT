package com.restaurant.reservationapi.service;

import com.restaurant.reservationapi.dto.request.CreateReservationRequest;
import com.restaurant.reservationapi.exception.ConflictException;
import com.restaurant.reservationapi.exception.ResourceNotFoundException;
import com.restaurant.reservationapi.exception.ValidationException;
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
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

/**
 * Test class for Reservation Validation functionality
 * Tests various validation rules for reservations
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Reservation Validation Tests")
class ReservationValidationTest {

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
    @DisplayName("Should throw ValidationException when table doesn't belong to restaurant")
    void shouldThrowValidationExceptionWhenTableDoesNotBelongToRestaurant() {
        // Arrange
        validRequest.setRestaurantId(999L); // Different restaurant
        when(tableRepository.findById(1L)).thenReturn(Optional.of(table));

        // Act & Assert
        ValidationException exception = assertThrows(
            ValidationException.class,
            () -> reservationService.createReservation(validRequest)
        );
        
        assertTrue(exception.getMessage().contains("does not belong to restaurant"));
        verify(reservationRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw ValidationException when booking in the past")
    void shouldThrowValidationExceptionWhenBookingInPast() {
        // Arrange
        validRequest.setReservationTime(LocalDateTime.now().minusDays(1));
        when(tableRepository.findById(1L)).thenReturn(Optional.of(table));
        when(customerService.findCustomerOrThrow(1L)).thenReturn(customer);

        // Act & Assert
        ValidationException exception = assertThrows(
            ValidationException.class,
            () -> reservationService.createReservation(validRequest)
        );
        
        assertTrue(exception.getMessage().contains("Cannot book reservations in the past"));
        verify(reservationRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw ValidationException when exceeding table capacity")
    void shouldThrowValidationExceptionWhenExceedingCapacity() {
        // Arrange
        validRequest.setNumberOfGuests(10); // Exceeds capacity of 4
        when(tableRepository.findById(1L)).thenReturn(Optional.of(table));
        when(customerService.findCustomerOrThrow(1L)).thenReturn(customer);

        // Act & Assert
        ValidationException exception = assertThrows(
            ValidationException.class,
            () -> reservationService.createReservation(validRequest)
        );
        
        assertTrue(exception.getMessage().contains("exceeds table capacity"));
        verify(reservationRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw ValidationException when booking outside opening hours")
    void shouldThrowValidationExceptionWhenOutsideOpeningHours() {
        // Arrange
        validRequest.setReservationTime(LocalDateTime.now().plusDays(1).withHour(23).withMinute(0));
        when(tableRepository.findById(1L)).thenReturn(Optional.of(table));
        when(customerService.findCustomerOrThrow(1L)).thenReturn(customer);

        // Act & Assert
        ValidationException exception = assertThrows(
            ValidationException.class,
            () -> reservationService.createReservation(validRequest)
        );
        
        assertTrue(exception.getMessage().contains("closing time") || 
                   exception.getMessage().contains("opening time") ||
                   exception.getMessage().contains("midnight"));
        verify(reservationRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw ConflictException when table is already booked")
    void shouldThrowConflictExceptionWhenTableAlreadyBooked() {
        // Arrange
        when(tableRepository.findById(1L)).thenReturn(Optional.of(table));
        when(customerService.findCustomerOrThrow(1L)).thenReturn(customer);
        
        Reservation existingReservation = new Reservation();
        when(reservationRepository.findConflictingReservations(anyLong(), any(), any()))
                .thenReturn(List.of(existingReservation));

        // Act & Assert
        ConflictException exception = assertThrows(
            ConflictException.class,
            () -> reservationService.createReservation(validRequest)
        );
        
        assertTrue(exception.getMessage().contains("Table is already booked"));
        verify(reservationRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when table not found")
    void shouldThrowResourceNotFoundExceptionWhenTableNotFound() {
        // Arrange
        when(tableRepository.findById(1L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(
            ResourceNotFoundException.class,
            () -> reservationService.createReservation(validRequest)
        );
        
        verify(reservationRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw ValidationException when booking before opening time")
    void shouldThrowValidationExceptionWhenBeforeOpeningTime() {
        // Arrange
        validRequest.setReservationTime(LocalDateTime.now().plusDays(1).withHour(9).withMinute(0));
        when(tableRepository.findById(1L)).thenReturn(Optional.of(table));
        when(customerService.findCustomerOrThrow(1L)).thenReturn(customer);

        // Act & Assert
        ValidationException exception = assertThrows(
            ValidationException.class,
            () -> reservationService.createReservation(validRequest)
        );
        
        assertTrue(exception.getMessage().contains("opening time") || 
                   exception.getMessage().contains("before"));
        verify(reservationRepository, never()).save(any());
    }
}
