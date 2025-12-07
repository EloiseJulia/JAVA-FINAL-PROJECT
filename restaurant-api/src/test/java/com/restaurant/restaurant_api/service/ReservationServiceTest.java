// src/test/java/com/restaurant/restaurant_api/service/ReservationServiceTest.java
package com.restaurant.restaurant_api.service;

import com.restaurant.restaurant_api.dto.CreateReservationRequest;
import com.restaurant.restaurant_api.exception.ConflictException;
import com.restaurant.restaurant_api.exception.ValidationException;
import com.restaurant.restaurant_api.model.*;
import com.restaurant.restaurant_api.repository.ReservationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ReservationServiceTest {

        @Mock
        private ReservationRepository reservationRepository;

        @Mock
        private CustomerService customerService;

        @Mock
        private RestaurantService restaurantService;

        @InjectMocks
        private ReservationService reservationService;

        private Customer customer;
        private Restaurant restaurant;
        private ReservationTable table;

        @BeforeEach
        void setUp() {
                customer = new Customer();
                customer.setId(1L);
                customer.setName("Ray");

                restaurant = new Restaurant();
                restaurant.setId(1L);
                restaurant.setOpeningTime(LocalTime.of(10, 0));
                restaurant.setClosingTime(LocalTime.of(22, 0));

                table = new ReservationTable();
                table.setId(1L);
                table.setTableNumber("A1");
                table.setCapacity(4);
                table.setRestaurant(restaurant);
        }

        @Test
        void shouldThrowValidationException_whenReservationTimeIsInPast() {
                // Given
                var request = new CreateReservationRequest(1L, 1L,
                                LocalDateTime.of(2020, 1, 1, 19, 0), 2);

                // When & Then
                assertThrows(ValidationException.class,
                                () -> reservationService.createReservation(request));
        }

        @Test
        void shouldThrowValidationException_whenExceedsTableCapacity() {
                // Given
                when(customerService.getCustomerById(1L)).thenReturn(customer);
                when(restaurantService.getTableById(1L)).thenReturn(table);

                var request = new CreateReservationRequest(1L, 1L,
                                LocalDateTime.of(2025, 12, 10, 19, 0), 5); // capacity = 4

                // When & Then
                assertThrows(ValidationException.class,
                                () -> reservationService.createReservation(request));
        }

        @Test
        void shouldThrowValidationException_whenOutsideOpeningHours() {
                // Given
                when(customerService.getCustomerById(1L)).thenReturn(customer);
                when(restaurantService.getTableById(1L)).thenReturn(table);

                var request = new CreateReservationRequest(1L, 1L,
                                LocalDateTime.of(2025, 12, 10, 9, 0), 2); // before 10:00

                // When & Then
                assertThrows(ValidationException.class,
                                () -> reservationService.createReservation(request));
        }

        @Test
        void shouldThrowConflictException_whenTableAlreadyBooked() {
                // Given
                when(customerService.getCustomerById(1L)).thenReturn(customer);
                when(restaurantService.getTableById(1L)).thenReturn(table);
                when(reservationRepository.existsByTableAndTimeOverlap(anyLong(), any(), any()))
                                .thenReturn(true);

                var request = new CreateReservationRequest(1L, 1L,
                                LocalDateTime.of(2025, 12, 10, 19, 0), 2);

                // When & Then
                assertThrows(ConflictException.class,
                                () -> reservationService.createReservation(request));
        }

        @Test
        void shouldCreateReservationSuccessfully() {
                // Given
                when(customerService.getCustomerById(1L)).thenReturn(customer);
                when(restaurantService.getTableById(1L)).thenReturn(table);
                when(reservationRepository.existsByTableAndTimeOverlap(anyLong(), any(), any()))
                                .thenReturn(false);
                when(reservationRepository.save(any(Reservation.class)))
                                .thenAnswer(invocation -> invocation.getArgument(0));

                var request = new CreateReservationRequest(1L, 1L,
                                LocalDateTime.of(2025, 12, 10, 19, 0), 2);

                // When
                var result = reservationService.createReservation(request);

                // Then
                assertNotNull(result);
                assertEquals(ReservationStatus.CONFIRMED, result.status());
                assertEquals("Ray", result.customerName());
                assertEquals("A1", result.tableNumber());
                verify(reservationRepository).save(any(Reservation.class));
        }
}