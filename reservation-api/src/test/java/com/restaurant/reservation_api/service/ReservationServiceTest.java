package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.CreateReservationRequest;
import com.restaurant.reservation_api.dto.response.ReservationResponse;
import com.restaurant.reservation_api.exception.BadRequestException;
import com.restaurant.reservation_api.exception.ConflictException;
import com.restaurant.reservation_api.model.entity.*;
import com.restaurant.reservation_api.model.enums.ReservationStatus;
import com.restaurant.reservation_api.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock
    private ReservationRepository reservationRepository;
    @Mock
    private CustomerRepository customerRepository;
    @Mock
    private RestaurantRepository restaurantRepository;
    @Mock
    private DiningTableRepository diningTableRepository;

    @InjectMocks
    private ReservationService reservationService;

    private Customer mockCustomer;
    private Restaurant mockRestaurant;
    private DiningTable mockTable;
    private CreateReservationRequest mockRequest;

    @BeforeEach
    void setUp() {
        // Prepare base data
        mockCustomer = new Customer("John", "john@test.com", "123");
        mockCustomer.setId(1L);

        mockRestaurant = new Restaurant("Pasta Place", "Address", "123",
                LocalTime.of(12, 0), LocalTime.of(22, 0));
        mockRestaurant.setId(1L);

        mockTable = new DiningTable(1, 4, mockRestaurant);
        mockTable.setId(1L);

        mockRequest = new CreateReservationRequest();
        mockRequest.setCustomerId(1L);
        mockRequest.setRestaurantId(1L);
        mockRequest.setDate(LocalDate.of(2025, 12, 25));
        mockRequest.setTime(LocalTime.of(14, 0));
        mockRequest.setPartySize(4);
    }

    // 1. Happy Path
    @Test
    @DisplayName("Should create reservation successfully when table is available")
    void shouldCreateReservationSuccessfully() {
        // Given
        when(customerRepository.findById(1L)).thenReturn(Optional.of(mockCustomer));
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(mockRestaurant));
        when(diningTableRepository.findByRestaurantIdAndCapacityGreaterThanEqualOrderByCapacityAsc(1L, 4))
                .thenReturn(List.of(mockTable));
        when(reservationRepository.existsByTableIdAndReservationDateAndReservationTimeAndStatusNot(
                any(), any(), any(), eq(ReservationStatus.CANCELLED)))
                .thenReturn(false);
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(invocation -> {
            Reservation r = invocation.getArgument(0);
            r.setId(100L);
            return r;
        });

        // When
        ReservationResponse response = reservationService.createReservation(mockRequest);

        // Then
        assertNotNull(response);
        assertEquals(100L, response.getId());
        assertEquals(ReservationStatus.PENDING, response.getStatus());
    }

    // 2. Error: Too Early
    @Test
    @DisplayName("Should throw BadRequest when time is before opening")
    void shouldThrowExceptionWhenTimeIsBeforeOpening() { // ✅ Updated naming
        mockRequest.setTime(LocalTime.of(11, 0));
        when(customerRepository.findById(1L)).thenReturn(Optional.of(mockCustomer));
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(mockRestaurant));

        assertThrows(BadRequestException.class, () -> {
            reservationService.createReservation(mockRequest);
        });
    }

    // 3. Error: Invalid Slot
    @Test
    @DisplayName("Should throw BadRequest when time is not in valid slot")
    void shouldThrowExceptionWhenTimeIsNotInValidSlot() {
        mockRequest.setTime(LocalTime.of(13, 0)); // 13:00 is not a 2-hour interval from 12:00
        when(customerRepository.findById(1L)).thenReturn(Optional.of(mockCustomer));
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(mockRestaurant));

        BadRequestException exception = assertThrows(BadRequestException.class, () -> {
            reservationService.createReservation(mockRequest);
        });
        assertTrue(exception.getMessage().contains("only allowed every"));
    }

    // 4. Error: Double Booking
    @Test
    @DisplayName("Should throw ConflictException when table is already booked")
    void shouldThrowExceptionWhenTableAlreadyBooked() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(mockCustomer));
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(mockRestaurant));
        when(diningTableRepository.findByRestaurantIdAndCapacityGreaterThanEqualOrderByCapacityAsc(1L, 4))
                .thenReturn(List.of(mockTable));

        // Mock conflict: exists returns true
        when(reservationRepository.existsByTableIdAndReservationDateAndReservationTimeAndStatusNot(
                any(), any(), any(), eq(ReservationStatus.CANCELLED)))
                .thenReturn(true);

        assertThrows(ConflictException.class, () -> {
            reservationService.createReservation(mockRequest);
        });
    }

    // 5. Error: Insufficient Capacity
    @Test
    @DisplayName("Should throw BadRequest when capacity is insufficient")
    void shouldThrowExceptionWhenCapacityIsInsufficient() {
        mockRequest.setPartySize(10);
        when(customerRepository.findById(1L)).thenReturn(Optional.of(mockCustomer));
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(mockRestaurant));

        when(diningTableRepository.findByRestaurantIdAndCapacityGreaterThanEqualOrderByCapacityAsc(1L, 10))
                .thenReturn(Collections.emptyList());

        assertThrows(BadRequestException.class, () -> {
            reservationService.createReservation(mockRequest);
        });
    }
}