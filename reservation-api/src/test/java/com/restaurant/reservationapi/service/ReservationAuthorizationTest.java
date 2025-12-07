package com.restaurant.reservationapi.service;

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
 * Test class for Reservation Authorization functionality
 * Tests RBAC (Role-Based Access Control) for reservation operations
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Reservation Authorization Tests")
class ReservationAuthorizationTest {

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

    /**
     * Helper method to set up security context for an admin user
     */
    private void setUpSecurityContextAsAdmin() {
        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                "admin", 
                null, 
                List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))
        );
        SecurityContextHolder.getContext().setAuthentication(auth);
    }

    @Test
    @DisplayName("Admin should be able to cancel any reservation")
    void adminShouldCancelAnyReservation() {
        // Arrange - Set up security context as admin
        setUpSecurityContextAsAdmin();
        
        // Customer with different user
        User differentUser = new User();
        differentUser.setId(2L);
        differentUser.setUsername("differentuser");
        
        Customer differentCustomer = new Customer();
        differentCustomer.setId(2L);
        differentCustomer.setUser(differentUser);
        
        Reservation reservation = new Reservation();
        reservation.setId(1L);
        reservation.setStatus(ReservationStatus.PENDING);
        reservation.setCustomer(differentCustomer);
        
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));
        when(reservationRepository.save(any(Reservation.class))).thenReturn(reservation);

        // Act
        reservationService.cancelReservation(1L);

        // Assert
        assertEquals(ReservationStatus.CANCELLED, reservation.getStatus());
        verify(reservationRepository, times(1)).save(reservation);
    }

    @Test
    @DisplayName("User should be able to cancel their own reservation")
    void userShouldCancelOwnReservation() {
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
    @DisplayName("Admin should have full access to all reservations")
    void adminShouldHaveFullAccessToAllReservations() {
        // Arrange - Set up security context as admin
        setUpSecurityContextAsAdmin();
        
        // Create multiple reservations with different customers
        User user1 = new User();
        user1.setId(1L);
        user1.setUsername("user1");
        
        User user2 = new User();
        user2.setId(2L);
        user2.setUsername("user2");
        
        Customer customer1 = new Customer();
        customer1.setId(1L);
        customer1.setUser(user1);
        
        Customer customer2 = new Customer();
        customer2.setId(2L);
        customer2.setUser(user2);
        
        Reservation reservation1 = new Reservation();
        reservation1.setId(1L);
        reservation1.setStatus(ReservationStatus.PENDING);
        reservation1.setCustomer(customer1);
        
        Reservation reservation2 = new Reservation();
        reservation2.setId(2L);
        reservation2.setStatus(ReservationStatus.CONFIRMED);
        reservation2.setCustomer(customer2);
        
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation1));
        when(reservationRepository.findById(2L)).thenReturn(Optional.of(reservation2));
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act - Admin cancels both reservations
        reservationService.cancelReservation(1L);
        reservationService.cancelReservation(2L);

        // Assert
        assertEquals(ReservationStatus.CANCELLED, reservation1.getStatus());
        assertEquals(ReservationStatus.CANCELLED, reservation2.getStatus());
        verify(reservationRepository, times(2)).save(any(Reservation.class));
    }

    @Test
    @DisplayName("Admin role should bypass ownership checks")
    void adminRoleShouldBypassOwnershipChecks() {
        // Arrange - Set up security context as admin
        setUpSecurityContextAsAdmin();
        
        // Create a reservation owned by a different user
        User otherUser = new User();
        otherUser.setId(999L);
        otherUser.setUsername("otheruser");
        
        Customer otherCustomer = new Customer();
        otherCustomer.setId(999L);
        otherCustomer.setUser(otherUser);
        
        Reservation reservation = new Reservation();
        reservation.setId(1L);
        reservation.setStatus(ReservationStatus.PENDING);
        reservation.setCustomer(otherCustomer);
        
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));
        when(reservationRepository.save(any(Reservation.class))).thenReturn(reservation);

        // Act - Admin should be able to cancel without ownership
        reservationService.cancelReservation(1L);

        // Assert
        assertEquals(ReservationStatus.CANCELLED, reservation.getStatus());
        verify(reservationRepository, times(1)).save(reservation);
    }
}
