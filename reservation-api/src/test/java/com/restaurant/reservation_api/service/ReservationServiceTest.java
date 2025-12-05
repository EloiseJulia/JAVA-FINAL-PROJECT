package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.ReservationCreateRequest;
import com.restaurant.reservation_api.dto.response.ReservationResponse;
import com.restaurant.reservation_api.enums.ReservationStatus;
import com.restaurant.reservation_api.exception.BadRequestException;
import com.restaurant.reservation_api.exception.ConflictException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.model.Customer;
import com.restaurant.reservation_api.model.Reservation;
import com.restaurant.reservation_api.model.Restaurant;
import com.restaurant.reservation_api.model.RestaurantTable;
import com.restaurant.reservation_api.repository.CustomerRepository;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.repository.RestaurantRepository;
import com.restaurant.reservation_api.repository.RestaurantTableRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ReservationServiceTest {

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
    private ReservationCreateRequest mockRequest;

    @BeforeEach
    void setUp() {
        mockCustomer = new Customer("John", "Doe", "john@test.com", "{noop}password123", "ROLE_USER", "1234567890");
        mockCustomer.setId(1L);

        mockRestaurant = new Restaurant("Pizza Place", "Address", "Phone", LocalTime.of(12, 0), LocalTime.of(22, 0));
        mockRestaurant.setId(1L);

        mockTable = new RestaurantTable("T1", 4, mockRestaurant);
        mockTable.setId(1L);

        mockRequest = new ReservationCreateRequest();
        mockRequest.setCustomerId(1L);
        mockRequest.setRestaurantId(1L);
        mockRequest.setReservationDate(LocalDate.now().plusDays(1));
        mockRequest.setStartTime(LocalTime.of(18, 0));
        mockRequest.setGuestCount(4);
    }

    @Test
    void createReservation_Success() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(mockCustomer));
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(mockRestaurant));
        when(restaurantTableRepository.findByRestaurantId(1L)).thenReturn(List.of(mockTable));
        when(reservationRepository.findActiveReservationsByTableDate(any(), any())).thenReturn(Collections.emptyList());
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(invocation -> {
            Reservation r = invocation.getArgument(0);
            r.setId(100L);
            return r;
        });

        ReservationResponse response = reservationService.createReservation(mockRequest);

        assertNotNull(response);
        assertEquals(100L, response.getId());
        assertEquals(ReservationStatus.PENDING, response.getStatus());
        assertEquals("T1", response.getTableNumber());
    }

    @Test
    void createReservation_CustomerNotFound_ThrowsException() {
        when(customerRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            reservationService.createReservation(mockRequest);
        });
    }

    @Test
    void createReservation_OutsideOpeningHours_ThrowsBadRequest() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(mockCustomer));
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(mockRestaurant));

        mockRequest.setStartTime(LocalTime.of(9, 0));

        assertThrows(BadRequestException.class, () -> {
            reservationService.createReservation(mockRequest);
        });
    }

    @Test
    void createReservation_NoSuitableTables_ThrowsConflict() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(mockCustomer));
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(mockRestaurant));

        mockRequest.setGuestCount(10);
        when(restaurantTableRepository.findByRestaurantId(1L)).thenReturn(List.of(mockTable)); // mockTable容量是4

        assertThrows(ConflictException.class, () -> {
            reservationService.createReservation(mockRequest);
        });
    }

    @Test
    void createReservation_TableConflict_ThrowsConflict() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(mockCustomer));
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(mockRestaurant));
        when(restaurantTableRepository.findByRestaurantId(1L)).thenReturn(List.of(mockTable));

        Reservation existingConflict = new Reservation();
        existingConflict.setStartTime(LocalTime.of(17, 0));
        when(reservationRepository.findActiveReservationsByTableDate(any(), any()))
                .thenReturn(List.of(existingConflict));

        assertThrows(ConflictException.class, () -> {
            reservationService.createReservation(mockRequest);
        });
    }
}