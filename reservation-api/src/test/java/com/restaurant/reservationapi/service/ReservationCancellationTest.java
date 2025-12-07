package com.restaurant.reservationapi.service;

import com.restaurant.reservationapi.exception.ConflictException;
import com.restaurant.reservationapi.model.*;
import com.restaurant.reservationapi.repository.ReservationRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Test class for Reservation Cancellation functionality
 * Tests the cancellation of reservations and related business rules
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Reservation Cancellation Tests")
class ReservationCancellationTest {

    @Mock
    private ReservationRepository reservationRepository;

    @InjectMocks
    private ReservationService reservationService;

    private Restaurant restaurant;
    private RestaurantTable table;
    private Customer customer;
    private User user;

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
    }

    @AfterEach
    void tearDown() {
        // Clear security context after each test
        SecurityContextHolder.clearContext();
    }

    /**
     * Helper method to set up security context for a regular user
     */
    private void setUpSecurityContextAsUser(String username) {
        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                username, 
                null, 
                List.of(new SimpleGrantedAuthority("ROLE_USER"))
        );
        SecurityContextHolder.getContext().setAuthentication(auth);
    }

    @Test
    @DisplayName("Should cancel reservation successfully")
    void shouldCancelReservationSuccessfully() {
        // Arrange - Set up security context as the owner
        setUpSecurityContextAsUser("testuser");
        
        Reservation reservation = new Reservation();
        reservation.setId(1L);
        reservation.setStatus(ReservationStatus.PENDING);
        reservation.setCustomer(customer);
        
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));
        when(reservationRepository.save(any(Reservation.class))).thenReturn(reservation);

        // Act
        reservationService.cancelReservation(1L);

        // Assert
        assertEquals(ReservationStatus.CANCELLED, reservation.getStatus());
        verify(reservationRepository, times(1)).save(reservation);
    }

    @Test
    @DisplayName("Should throw ConflictException when cancelling already cancelled reservation")
    void shouldThrowConflictExceptionWhenCancellingAlreadyCancelled() {
        // Arrange - Set up security context as the owner
        setUpSecurityContextAsUser("testuser");
        
        Reservation reservation = new Reservation();
        reservation.setId(1L);
        reservation.setStatus(ReservationStatus.CANCELLED);
        reservation.setCustomer(customer);
        
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));

        // Act & Assert
        ConflictException exception = assertThrows(
            ConflictException.class,
            () -> reservationService.cancelReservation(1L)
        );
        
        assertTrue(exception.getMessage().contains("already cancelled"));
        verify(reservationRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw ConflictException when cancelling completed reservation")
    void shouldThrowConflictExceptionWhenCancellingCompleted() {
        // Arrange - Set up security context as the owner
        setUpSecurityContextAsUser("testuser");
        
        Reservation reservation = new Reservation();
        reservation.setId(1L);
        reservation.setStatus(ReservationStatus.COMPLETED);
        reservation.setCustomer(customer);
        
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));

        // Act & Assert
        ConflictException exception = assertThrows(
            ConflictException.class,
            () -> reservationService.cancelReservation(1L)
        );
        
        assertTrue(exception.getMessage().contains("Cannot cancel a completed reservation"));
        verify(reservationRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should cancel confirmed reservation successfully")
    void shouldCancelConfirmedReservationSuccessfully() {
        // Arrange - Set up security context as the owner
        setUpSecurityContextAsUser("testuser");
        
        Reservation reservation = new Reservation();
        reservation.setId(1L);
        reservation.setStatus(ReservationStatus.CONFIRMED);
        reservation.setCustomer(customer);
        
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));
        when(reservationRepository.save(any(Reservation.class))).thenReturn(reservation);

        // Act
        reservationService.cancelReservation(1L);

        // Assert
        assertEquals(ReservationStatus.CANCELLED, reservation.getStatus());
        verify(reservationRepository, times(1)).save(reservation);
    }

    @Test
    @DisplayName("Should preserve reservation details when cancelling")
    void shouldPreserveReservationDetailsWhenCancelling() {
        // Arrange - Set up security context as the owner
        setUpSecurityContextAsUser("testuser");
        
        Reservation reservation = new Reservation();
        reservation.setId(1L);
        reservation.setStatus(ReservationStatus.PENDING);
        reservation.setCustomer(customer);
        reservation.setTable(table);
        reservation.setNumberOfGuests(3);
        
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));
        when(reservationRepository.save(any(Reservation.class))).thenReturn(reservation);

        // Act
        reservationService.cancelReservation(1L);

        // Assert
        assertEquals(ReservationStatus.CANCELLED, reservation.getStatus());
        assertEquals(customer, reservation.getCustomer());
        assertEquals(table, reservation.getTable());
        assertEquals(3, reservation.getNumberOfGuests());
        verify(reservationRepository, times(1)).save(reservation);
    }
}
