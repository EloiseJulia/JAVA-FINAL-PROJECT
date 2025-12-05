package com.restaurant.reservationapi.service;

import com.restaurant.reservationapi.dto.request.CreateReservationRequest;
import com.restaurant.reservationapi.dto.response.ReservationResponse;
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
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ReservationService Tests")
class ReservationServiceTest {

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
}
