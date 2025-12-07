package com.restaurant.reservationapi.service;

import com.restaurant.reservationapi.dto.response.ReservationResponse;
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

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Test class for Reservation Query functionality
 * Tests retrieval and querying of reservations
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Reservation Query Tests")
class ReservationQueryTest {

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private CustomerService customerService;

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
    @DisplayName("Should get customer reservations successfully")
    void shouldGetCustomerReservationsSuccessfully() {
        // Arrange - Set up security context as the owner
        setUpSecurityContextAsUser("testuser");
        
        when(customerService.findCustomerOrThrow(1L)).thenReturn(customer);
        
        Reservation reservation = new Reservation();
        reservation.setId(1L);
        reservation.setTable(table);
        reservation.setCustomer(customer);
        reservation.setReservationTime(LocalDateTime.now().plusDays(1));
        reservation.setNumberOfGuests(2);
        reservation.setStatus(ReservationStatus.PENDING);
        
        when(reservationRepository.findByCustomerId(1L)).thenReturn(List.of(reservation));

        // Act
        List<ReservationResponse> responses = reservationService.getCustomerReservations(1L);

        // Assert
        assertNotNull(responses);
        assertEquals(1, responses.size());
        assertEquals(1L, responses.get(0).getId());
        verify(reservationRepository, times(1)).findByCustomerId(1L);
    }

    @Test
    @DisplayName("Should return empty list when customer has no reservations")
    void shouldReturnEmptyListWhenCustomerHasNoReservations() {
        // Arrange - Set up security context as the owner
        setUpSecurityContextAsUser("testuser");
        
        when(customerService.findCustomerOrThrow(1L)).thenReturn(customer);
        when(reservationRepository.findByCustomerId(1L)).thenReturn(Collections.emptyList());

        // Act
        List<ReservationResponse> responses = reservationService.getCustomerReservations(1L);

        // Assert
        assertNotNull(responses);
        assertTrue(responses.isEmpty());
        verify(reservationRepository, times(1)).findByCustomerId(1L);
    }

    @Test
    @DisplayName("Should get multiple customer reservations")
    void shouldGetMultipleCustomerReservations() {
        // Arrange - Set up security context as the owner
        setUpSecurityContextAsUser("testuser");
        
        when(customerService.findCustomerOrThrow(1L)).thenReturn(customer);
        
        Reservation reservation1 = new Reservation();
        reservation1.setId(1L);
        reservation1.setTable(table);
        reservation1.setCustomer(customer);
        reservation1.setReservationTime(LocalDateTime.now().plusDays(1));
        reservation1.setNumberOfGuests(2);
        reservation1.setStatus(ReservationStatus.PENDING);
        
        Reservation reservation2 = new Reservation();
        reservation2.setId(2L);
        reservation2.setTable(table);
        reservation2.setCustomer(customer);
        reservation2.setReservationTime(LocalDateTime.now().plusDays(2));
        reservation2.setNumberOfGuests(4);
        reservation2.setStatus(ReservationStatus.CONFIRMED);
        
        when(reservationRepository.findByCustomerId(1L)).thenReturn(List.of(reservation1, reservation2));

        // Act
        List<ReservationResponse> responses = reservationService.getCustomerReservations(1L);

        // Assert
        assertNotNull(responses);
        assertEquals(2, responses.size());
        assertEquals(1L, responses.get(0).getId());
        assertEquals(2L, responses.get(1).getId());
        verify(reservationRepository, times(1)).findByCustomerId(1L);
    }

    @Test
    @DisplayName("Should get reservations with different statuses")
    void shouldGetReservationsWithDifferentStatuses() {
        // Arrange - Set up security context as the owner
        setUpSecurityContextAsUser("testuser");
        
        when(customerService.findCustomerOrThrow(1L)).thenReturn(customer);
        
        Reservation pendingReservation = new Reservation();
        pendingReservation.setId(1L);
        pendingReservation.setTable(table);
        pendingReservation.setCustomer(customer);
        pendingReservation.setReservationTime(LocalDateTime.now().plusDays(1));
        pendingReservation.setNumberOfGuests(2);
        pendingReservation.setStatus(ReservationStatus.PENDING);
        
        Reservation confirmedReservation = new Reservation();
        confirmedReservation.setId(2L);
        confirmedReservation.setTable(table);
        confirmedReservation.setCustomer(customer);
        confirmedReservation.setReservationTime(LocalDateTime.now().plusDays(2));
        confirmedReservation.setNumberOfGuests(3);
        confirmedReservation.setStatus(ReservationStatus.CONFIRMED);
        
        Reservation cancelledReservation = new Reservation();
        cancelledReservation.setId(3L);
        cancelledReservation.setTable(table);
        cancelledReservation.setCustomer(customer);
        cancelledReservation.setReservationTime(LocalDateTime.now().plusDays(3));
        cancelledReservation.setNumberOfGuests(4);
        cancelledReservation.setStatus(ReservationStatus.CANCELLED);
        
        when(reservationRepository.findByCustomerId(1L))
                .thenReturn(List.of(pendingReservation, confirmedReservation, cancelledReservation));

        // Act
        List<ReservationResponse> responses = reservationService.getCustomerReservations(1L);

        // Assert
        assertNotNull(responses);
        assertEquals(3, responses.size());
        assertEquals(ReservationStatus.PENDING, responses.get(0).getStatus());
        assertEquals(ReservationStatus.CONFIRMED, responses.get(1).getStatus());
        assertEquals(ReservationStatus.CANCELLED, responses.get(2).getStatus());
        verify(reservationRepository, times(1)).findByCustomerId(1L);
    }

    @Test
    @DisplayName("Should include restaurant name in reservation response")
    void shouldIncludeRestaurantNameInResponse() {
        // Arrange - Set up security context as the owner
        setUpSecurityContextAsUser("testuser");
        
        when(customerService.findCustomerOrThrow(1L)).thenReturn(customer);
        
        Reservation reservation = new Reservation();
        reservation.setId(1L);
        reservation.setTable(table);
        reservation.setCustomer(customer);
        reservation.setReservationTime(LocalDateTime.now().plusDays(1));
        reservation.setNumberOfGuests(2);
        reservation.setStatus(ReservationStatus.PENDING);
        
        when(reservationRepository.findByCustomerId(1L)).thenReturn(List.of(reservation));

        // Act
        List<ReservationResponse> responses = reservationService.getCustomerReservations(1L);

        // Assert
        assertNotNull(responses);
        assertEquals(1, responses.size());
        assertEquals("Test Restaurant", responses.get(0).getRestaurantName());
        verify(reservationRepository, times(1)).findByCustomerId(1L);
    }

    @Test
    @DisplayName("Should include table information in reservation response")
    void shouldIncludeTableInformationInResponse() {
        // Arrange - Set up security context as the owner
        setUpSecurityContextAsUser("testuser");
        
        when(customerService.findCustomerOrThrow(1L)).thenReturn(customer);
        
        Reservation reservation = new Reservation();
        reservation.setId(1L);
        reservation.setTable(table);
        reservation.setCustomer(customer);
        reservation.setReservationTime(LocalDateTime.now().plusDays(1));
        reservation.setNumberOfGuests(2);
        reservation.setStatus(ReservationStatus.PENDING);
        
        when(reservationRepository.findByCustomerId(1L)).thenReturn(List.of(reservation));

        // Act
        List<ReservationResponse> responses = reservationService.getCustomerReservations(1L);

        // Assert
        assertNotNull(responses);
        assertEquals(1, responses.size());
        assertEquals(1, responses.get(0).getTableNumber());
        verify(reservationRepository, times(1)).findByCustomerId(1L);
    }
}
