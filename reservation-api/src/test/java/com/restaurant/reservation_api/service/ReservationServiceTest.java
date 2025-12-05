package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.CreateReservationRequest;
import com.restaurant.reservation_api.entity.*;
import com.restaurant.reservation_api.exception.BusinessException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.repository.CustomerRepository;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.repository.RestaurantTableRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@SuppressWarnings("null")
class ReservationServiceTest {

    @Mock // Simulate a repository (without connecting to a real database).
    private ReservationRepository reservationRepository;
    @Mock
    private CustomerRepository customerRepository;
    @Mock
    private RestaurantTableRepository tableRepository;

    @InjectMocks // Inject the simulated repository into the Service.
    private ReservationService reservationService;

    private Customer mockCustomer;
    private RestaurantTable mockTable;
    private Restaurant mockRestaurant;
    private CreateReservationRequest mockRequest;

    @BeforeEach
    void setUp() {
        mockCustomer = new Customer();
        mockCustomer.setId(1L);

        mockRestaurant = new Restaurant();
        mockRestaurant.setOpenTime(LocalTime.of(10, 0));
        mockRestaurant.setCloseTime(LocalTime.of(22, 0));

        mockTable = new RestaurantTable();
        mockTable.setId(1L);
        mockTable.setCapacity(4);
        mockTable.setRestaurant(mockRestaurant);

        mockRequest = new CreateReservationRequest();
        mockRequest.setCustomerId(1L);
        mockRequest.setTableId(1L);
        mockRequest.setGuestCount(2);
        mockRequest.setDateTime(LocalDateTime.of(2025, 12, 25, 18, 0));
    }

    // Test 1: Appointment successfully created (Happy Path)
    @Test
    void createReservation_Success() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(mockCustomer));
        when(tableRepository.findById(1L)).thenReturn(Optional.of(mockTable));

        when(reservationRepository.findConflictingReservations(any(), any(), any(), any()))
                .thenReturn(Collections.emptyList());

        when(reservationRepository.save(any(Reservation.class))).thenAnswer(invocation -> invocation.getArgument(0));


        Reservation result = reservationService.createReservation(mockRequest);

        assertNotNull(result);
        assertEquals(ReservationStatus.PENDING, result.getStatus());
        verify(reservationRepository).save(any(Reservation.class));
    }

    // 2: Failure (Customer Not Found)
    @Test
    void createReservation_CustomerNotFound() {
        // Given
        when(customerRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(ResourceNotFoundException.class, () -> {
            reservationService.createReservation(mockRequest);
        });
    }

    // 3: Failure (Capacity Exceeded)
    @Test
    void createReservation_CapacityExceeded() {
        // Given
        mockTable.setCapacity(2);
        mockRequest.setGuestCount(4);
        
        when(customerRepository.findById(1L)).thenReturn(Optional.of(mockCustomer));
        when(tableRepository.findById(1L)).thenReturn(Optional.of(mockTable));

        // When & Then
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            reservationService.createReservation(mockRequest);
        });
        assertTrue(exception.getMessage().contains("capacity exceeded"));
    }

    // 4: Failure (Outside Opening Hours)
    @Test
    void createReservation_RestaurantClosed() {
        // Given
        mockRequest.setDateTime(LocalDateTime.of(2025, 12, 25, 23, 0));

        when(customerRepository.findById(1L)).thenReturn(Optional.of(mockCustomer));
        when(tableRepository.findById(1L)).thenReturn(Optional.of(mockTable));

        // When & Then
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            reservationService.createReservation(mockRequest);
        });
        assertTrue(exception.getMessage().contains("Restaurant is closed"));
    }

    // 5: Failure (Double Booking / Conflict)
    @Test
    void createReservation_ConflictDetected() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(mockCustomer));
        when(tableRepository.findById(1L)).thenReturn(Optional.of(mockTable));
        
        when(reservationRepository.findConflictingReservations(any(), any(), any(), any()))
                .thenReturn(List.of(new Reservation()));

        // When & Then
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            reservationService.createReservation(mockRequest);
        });
        assertTrue(exception.getMessage().contains("already booked"));
    }
}