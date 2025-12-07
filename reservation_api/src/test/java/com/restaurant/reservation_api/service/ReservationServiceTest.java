package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.exception.BusinessException;
import com.restaurant.reservation_api.model.dto.ReservationRequestDTO;
import com.restaurant.reservation_api.model.entity.Customer;
import com.restaurant.reservation_api.model.entity.Reservation;
import com.restaurant.reservation_api.model.entity.Restaurant;
import com.restaurant.reservation_api.model.entity.RestaurantTable;
import com.restaurant.reservation_api.model.enums.ReservationStatus;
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

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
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
    private RestaurantTableRepository tableRepository;

    @InjectMocks
    private ReservationService reservationService;

    private ReservationRequestDTO request;
    private Customer customer;
    private Restaurant restaurant;
    private RestaurantTable table;

    @BeforeEach
    void setUp() {
        request = new ReservationRequestDTO();
        request.setCustomerId(1L);
        request.setRestaurantId(1L);
        request.setGuestCount(2);
        request.setReservationTime(LocalDateTime.of(2025, 12, 25, 18, 0));

        customer = new Customer();
        customer.setId(1L);
        customer.setEmail("test@example.com");

        restaurant = new Restaurant();
        restaurant.setId(1L);
        restaurant.setOpenTime(LocalTime.of(10, 0));
        restaurant.setCloseTime(LocalTime.of(22, 0));

        table = new RestaurantTable();
        table.setId(1L);
        table.setCapacity(4);
        table.setRestaurant(restaurant);
    }

    @Test
    void createReservation_Success() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));
        
        List<RestaurantTable> tables = new ArrayList<>();
        tables.add(table);
        when(tableRepository.findByRestaurantIdAndCapacityGreaterThanEqualOrderByCapacityAsc(1L, 2))
                .thenReturn(tables);

        when(reservationRepository.findConflictingReservations(any(), any(), any()))
                .thenReturn(Collections.emptyList());

        when(reservationRepository.save(any(Reservation.class))).thenAnswer(invocation -> {
            Reservation r = invocation.getArgument(0);
            r.setId(100L);
            return r;
        });

        Reservation result = reservationService.createReservation(request);

        assertNotNull(result);
        assertEquals(100L, result.getId());
        assertEquals(ReservationStatus.PENDING, result.getStatus());
        verify(reservationRepository, times(1)).save(any(Reservation.class));
    }

    @Test
    void createReservation_OutsideOpeningHours_ShouldThrowException() {
        request.setReservationTime(LocalDateTime.of(2025, 12, 25, 8, 0));

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            reservationService.createReservation(request);
        });

        assertTrue(exception.getMessage().contains("outside of opening hours"));
        verify(reservationRepository, never()).save(any());
    }

    @Test
    void createReservation_NoCapacity_ShouldThrowException() {
        request.setGuestCount(10);

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));
        
        when(tableRepository.findByRestaurantIdAndCapacityGreaterThanEqualOrderByCapacityAsc(1L, 10))
                .thenReturn(Collections.emptyList());

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            reservationService.createReservation(request);
        });

        assertEquals("No tables available for this guest count (Capacity exceeded).", exception.getMessage());
    }

    @Test
    void createReservation_Conflict_ShouldThrowException() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));
        
        List<RestaurantTable> tables = new ArrayList<>();
        tables.add(table);
        when(tableRepository.findByRestaurantIdAndCapacityGreaterThanEqualOrderByCapacityAsc(1L, 2))
                .thenReturn(tables);

        List<Reservation> conflicts = new ArrayList<>();
        conflicts.add(new Reservation()); 
        
        when(reservationRepository.findConflictingReservations(any(), any(), any()))
                .thenReturn(conflicts);

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            reservationService.createReservation(request);
        });

        assertEquals("No tables available for the selected time slot. Fully booked for the day.", exception.getMessage());
    }

    @Test
    void createReservation_CustomerNotFound_ShouldThrowException() {
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));

        when(customerRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> {
            reservationService.createReservation(request);
        });
    }



    @Test
    void confirmReservation_Success() {

        Reservation pendingReservation = new Reservation();
        pendingReservation.setId(1L);
        pendingReservation.setStatus(ReservationStatus.PENDING); 

        when(reservationRepository.findById(1L)).thenReturn(Optional.of(pendingReservation));

        reservationService.confirmReservation(1L);

        assertEquals(ReservationStatus.CONFIRMED, pendingReservation.getStatus()); 
        verify(reservationRepository, times(1)).save(pendingReservation);
    }

    @Test
    void confirmReservation_WrongStatus_ShouldThrowException() {
        Reservation cancelledReservation = new Reservation();
        cancelledReservation.setId(1L);
        cancelledReservation.setStatus(ReservationStatus.CANCELLED);

        when(reservationRepository.findById(1L)).thenReturn(Optional.of(cancelledReservation));
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            reservationService.confirmReservation(1L);
        });

        assertEquals("Only PENDING reservations can be confirmed.", exception.getMessage());
        verify(reservationRepository, never()).save(any());
    }



    @Test
    void completeReservation_Success() {
        Reservation confirmedReservation = new Reservation();
        confirmedReservation.setId(1L);
        confirmedReservation.setStatus(ReservationStatus.CONFIRMED);

        when(reservationRepository.findById(1L)).thenReturn(Optional.of(confirmedReservation));
        reservationService.completeReservation(1L);
        assertEquals(ReservationStatus.COMPLETED, confirmedReservation.getStatus());
        verify(reservationRepository, times(1)).save(confirmedReservation);
    }

    @Test
    void completeReservation_FromPending_ShouldThrowException() {
        Reservation pendingReservation = new Reservation();
        pendingReservation.setId(1L);
        pendingReservation.setStatus(ReservationStatus.PENDING);

        when(reservationRepository.findById(1L)).thenReturn(Optional.of(pendingReservation));

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            reservationService.completeReservation(1L);
        });

        assertEquals("Only CONFIRMED reservations can be completed.", exception.getMessage());
        verify(reservationRepository, never()).save(any());
    }
}