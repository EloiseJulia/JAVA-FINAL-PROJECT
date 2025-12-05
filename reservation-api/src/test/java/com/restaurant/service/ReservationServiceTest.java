package com.restaurant.service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;  // 修复：改为 enums
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.restaurant.exception.ConflictException;
import com.restaurant.model.dto.request.CreateReservationRequest;  // 添加import：修复Optional找不到
import com.restaurant.model.dto.response.ReservationResponse;
import com.restaurant.model.entity.Customer;
import com.restaurant.model.entity.Reservation;
import com.restaurant.model.entity.Restaurant;
import com.restaurant.model.entity.RestaurantTable;
import com.restaurant.model.enums.ReservationStatus;
import com.restaurant.repository.ReservationRepository;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private CustomerService customerService;

    @Mock
    private RestaurantService restaurantService;

    @InjectMocks
    private ReservationService reservationService;

    private Customer customer;
    private RestaurantTable restaurantTable;
    private Restaurant restaurant;

    @BeforeEach
    void setUp() {
        customer = new Customer();
        customer.setId(1L);
        restaurantTable = new RestaurantTable();
        restaurantTable.setId(1L);
        restaurantTable.setCapacity(4);
        restaurant = new Restaurant();
        restaurant.setId(1L);
        restaurant.setOpeningTime(LocalTime.of(12, 0));
        restaurant.setClosingTime(LocalTime.of(22, 0));
        restaurantTable.setRestaurant(restaurant);
    }

    @Test
    void shouldCreateReservationSuccessfully() {
        // Given
        CreateReservationRequest request = new CreateReservationRequest();
        request.setCustomerId(1L);
        request.setTableId(1L);
        request.setDate(LocalDate.now().plusDays(1));
        request.setStartTime(LocalTime.of(14, 0));
        request.setNumberOfGuests(2);

        when(customerService.getCustomerById(1L)).thenReturn(customer);
        when(restaurantService.getTablesByRestaurantId(any(Long.class))).thenReturn(List.of(restaurantTable));
        when(reservationRepository.findConflictingReservation(any(), any(), any(), any())).thenReturn(Optional.empty());
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(inv -> {
            Reservation r = inv.getArgument(0);
            r.setId(1L);
            return r;
        });

        // When
        ReservationResponse response = reservationService.createReservation(request);

        // Then
        assertNotNull(response);
        assertEquals(ReservationStatus.PENDING, response.getStatus());
        verify(reservationRepository, times(1)).save(any(Reservation.class));
    }

    @Test
    void shouldThrowExceptionWhenDoubleBooking() {
        // Given
        CreateReservationRequest request = new CreateReservationRequest();
        request.setCustomerId(1L);
        request.setTableId(1L);
        request.setDate(LocalDate.now().plusDays(1));
        request.setStartTime(LocalTime.of(14, 0));
        request.setNumberOfGuests(2);

        when(customerService.getCustomerById(1L)).thenReturn(customer);
        when(restaurantService.getTablesByRestaurantId(any(Long.class))).thenReturn(List.of(restaurantTable));
        when(reservationRepository.findConflictingReservation(any(), any(), any(), any())).thenReturn(Optional.of(new Reservation()));

        // When & Then
        assertThrows(ConflictException.class, () -> reservationService.createReservation(request));
    }

    @Test
    void shouldThrowExceptionWhenPastDate() {
        // Given
        CreateReservationRequest request = new CreateReservationRequest();
        request.setCustomerId(1L);
        request.setTableId(1L);
        request.setDate(LocalDate.now().minusDays(1));
        request.setStartTime(LocalTime.of(14, 0));
        request.setNumberOfGuests(2);

        when(customerService.getCustomerById(1L)).thenReturn(customer);
        when(restaurantService.getTablesByRestaurantId(any(Long.class))).thenReturn(List.of(restaurantTable));

        // When & Then
        assertThrows(ConflictException.class, () -> reservationService.createReservation(request));
    }

    @Test
    void shouldCancelPendingReservation() {
        // Given
        Reservation reservation = new Reservation();
        reservation.setId(1L);
        reservation.setStatus(ReservationStatus.PENDING);
        when(reservationRepository.findByIdAndCustomerId(1L, 1L)).thenReturn(Optional.of(reservation));
        when(reservationRepository.save(any(Reservation.class))).thenReturn(reservation);

        // When
        ReservationResponse response = reservationService.cancelReservation(1L, 1L);

        // Then
        assertEquals(ReservationStatus.CANCELLED, response.getStatus());
    }

    @Test
    void shouldThrowWhenCancelCompleted() {
        // Given
        Reservation reservation = new Reservation();
        reservation.setId(1L);
        reservation.setStatus(ReservationStatus.COMPLETED);
        when(reservationRepository.findByIdAndCustomerId(1L, 1L)).thenReturn(Optional.of(reservation));

        // When & Then
        assertThrows(ConflictException.class, () -> reservationService.cancelReservation(1L, 1L));
    }

    @Test
    void shouldReturnAvailableTables() {
        // Given
        when(restaurantService.getRestaurantById(1L)).thenReturn(restaurant);
        when(reservationRepository.findConflictingReservation(any(), any(), any(), any())).thenReturn(Optional.empty());

        // When
        var response = reservationService.checkAvailability(1L, LocalDate.now().plusDays(1), LocalTime.of(14, 0));

        // Then
        assertFalse(response.getAvailableTableIds().isEmpty());
    }
}