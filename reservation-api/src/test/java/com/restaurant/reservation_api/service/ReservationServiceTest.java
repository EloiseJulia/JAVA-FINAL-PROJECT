package com.restaurant.reservation_api.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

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

import com.restaurant.reservation_api.dto.request.CreateReservationRequest;
import com.restaurant.reservation_api.dto.response.ReservationResponse;
import com.restaurant.reservation_api.enums.ReservationStatus;
import com.restaurant.reservation_api.enums.Role;
import com.restaurant.reservation_api.exception.ConflictException;
import com.restaurant.reservation_api.model.Customer;
import com.restaurant.reservation_api.model.Reservation;
import com.restaurant.reservation_api.model.Restaurant;
import com.restaurant.reservation_api.model.RestaurantTable;
import com.restaurant.reservation_api.repository.CustomerRepository;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.repository.RestaurantRepository;
import com.restaurant.reservation_api.repository.RestaurantTableRepository;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock
    private ReservationRepository reservationRepository;
    @Mock
    private RestaurantRepository restaurantRepository;
    @Mock
    private CustomerRepository customerRepository;
    @Mock
    private RestaurantTableRepository restaurantTableRepository;

    @InjectMocks
    private ReservationService reservationService;

    private Customer mockCustomer;
    private Restaurant mockRestaurant;
    private RestaurantTable mockTable;
    private CreateReservationRequest mockRequest;

    @BeforeEach
    void setUp() {
        mockRestaurant = new Restaurant();
        mockRestaurant.setId(1L);
        mockRestaurant.setName("Test Restaurant");
        mockRestaurant.setOpeningTime(LocalTime.of(9, 0));
        mockRestaurant.setClosingTime(LocalTime.of(22, 0));

        mockCustomer = new Customer();
        mockCustomer.setId(1L);
        mockCustomer.setEmail("test@test.com");
        mockCustomer.setRole(Role.CUSTOMER);

        mockTable = new RestaurantTable("A1", 4, mockRestaurant);
        mockTable.setId(10L);

        LocalDateTime tomorrowNoon = LocalDateTime.now().plusDays(1).withHour(12).withMinute(0).withSecond(0)
                .withNano(0);
        mockRequest = new CreateReservationRequest(1L, tomorrowNoon, 2);
    }

    @Test
    void createReservation_Success() {
        // Given
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(mockRestaurant));
        when(customerRepository.findByEmail("test@test.com")).thenReturn(Optional.of(mockCustomer));

        when(restaurantTableRepository.findByRestaurantIdAndCapacityGreaterThanEqualOrderByCapacityAsc(1L, 2))
                .thenReturn(List.of(mockTable));

        when(reservationRepository.findByTableIdAndReservationTimeBetweenAndStatusNot(
                eq(10L), any(), any(), eq(ReservationStatus.CANCELLED)))
                .thenReturn(Collections.emptyList());

        when(reservationRepository.save(any(Reservation.class))).thenAnswer(invocation -> {
            Reservation r = invocation.getArgument(0);
            r.setId(999L);
            return r;
        });

        // When
        ReservationResponse response = reservationService.createReservation(mockRequest, "test@test.com");

        // Then
        assertNotNull(response);
        assertEquals(999L, response.getId());
        assertEquals("A1", response.getTableName());
        assertEquals(ReservationStatus.PENDING, response.getStatus());

        verify(reservationRepository, times(1)).save(any(Reservation.class));
    }

    @Test
    void createReservation_NoCapacity_ThrowsException() {
        // Given
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(mockRestaurant));
        when(customerRepository.findByEmail("test@test.com")).thenReturn(Optional.of(mockCustomer));
        when(restaurantTableRepository.findByRestaurantIdAndCapacityGreaterThanEqualOrderByCapacityAsc(1L, 2))
                .thenReturn(Collections.emptyList());

        // When & Then
        ConflictException exception = assertThrows(ConflictException.class, () -> {
            reservationService.createReservation(mockRequest, "test@test.com");
        });

        assertEquals("No tables found with sufficient capacity", exception.getMessage());
        verify(reservationRepository, never()).save(any());
    }

    @Test
    void createReservation_AllTablesBooked_ThrowsException() {
        // Given
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(mockRestaurant));
        when(customerRepository.findByEmail("test@test.com")).thenReturn(Optional.of(mockCustomer));
        when(restaurantTableRepository.findByRestaurantIdAndCapacityGreaterThanEqualOrderByCapacityAsc(1L, 2))
                .thenReturn(List.of(mockTable));

        Reservation existingConflict = new Reservation();
        existingConflict.setReservationTime(mockRequest.getReservationTime());

        when(reservationRepository.findByTableIdAndReservationTimeBetweenAndStatusNot(
                eq(10L), any(), any(), eq(ReservationStatus.CANCELLED)))
                .thenReturn(List.of(existingConflict));

        // When & Then
        ConflictException exception = assertThrows(ConflictException.class, () -> {
            reservationService.createReservation(mockRequest, "test@test.com");
        });

        assertEquals("All tables are booked for this time slot", exception.getMessage());
        verify(reservationRepository, never()).save(any());
    }

    @Test
    void cancelReservation_Success() {
        Long reservationId = 100L;
        String userEmail = "test@test.com";

        Reservation existingReservation = new Reservation();
        existingReservation.setId(reservationId);
        existingReservation.setStatus(ReservationStatus.PENDING);

        Customer owner = new Customer();
        owner.setEmail(userEmail);
        existingReservation.setCustomer(owner);

        Customer currentUser = new Customer();
        currentUser.setEmail(userEmail);
        currentUser.setRole(Role.CUSTOMER);

        when(reservationRepository.findById(reservationId)).thenReturn(Optional.of(existingReservation));
        when(customerRepository.findByEmail(userEmail)).thenReturn(Optional.of(currentUser));

        reservationService.cancelReservation(reservationId, userEmail);

        assertEquals(ReservationStatus.CANCELLED, existingReservation.getStatus());
        verify(reservationRepository, times(1)).save(existingReservation);
    }

    @Test
    void cancelReservation_NotOwner_ThrowsException() {
        Long reservationId = 100L;
        String hackerEmail = "hacker@test.com";

        Reservation existingReservation = new Reservation();
        existingReservation.setId(reservationId);

        Customer owner = new Customer();
        owner.setEmail("owner@test.com");
        existingReservation.setCustomer(owner);

        Customer hacker = new Customer();
        hacker.setEmail(hackerEmail);
        hacker.setRole(Role.CUSTOMER);

        when(reservationRepository.findById(reservationId)).thenReturn(Optional.of(existingReservation));
        when(customerRepository.findByEmail(hackerEmail)).thenReturn(Optional.of(hacker));

        org.springframework.security.access.AccessDeniedException exception = assertThrows(
                org.springframework.security.access.AccessDeniedException.class,
                () -> reservationService.cancelReservation(reservationId, hackerEmail));

        assertEquals("You do not have permission to cancel this reservation", exception.getMessage());
        verify(reservationRepository, never()).save(any());
    }
}