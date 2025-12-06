package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.CreateReservationRequest;
import com.restaurant.reservation_api.entity.Customer;
import com.restaurant.reservation_api.entity.Reservation;
import com.restaurant.reservation_api.entity.ReservationStatus;
import com.restaurant.reservation_api.entity.Restaurant;
import com.restaurant.reservation_api.entity.RestaurantTable;
import com.restaurant.reservation_api.exception.BusinessRuleException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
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
    
    private Customer customer;
    private Restaurant restaurant;
    private RestaurantTable table;
    private CreateReservationRequest request;
    
    @BeforeEach
    void setUp() {
        customer = new Customer("John", "Doe", "john@example.com", "1234567890");
        customer.setId(1L);
        
        restaurant = new Restaurant("Test Restaurant", "123 Main St", "555-0100", 
                                    LocalTime.of(10, 0), LocalTime.of(22, 0));
        restaurant.setId(1L);
        
        table = new RestaurantTable("T1", 4, restaurant);
        table.setId(1L);
        
        request = new CreateReservationRequest(
            1L, 1L, LocalDateTime.now().plusDays(1).withHour(19), 4, null
        );
    }
    
    @Test
    void testCreateReservation_Success() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));
        when(tableRepository.findAvailableTables(any(), any(), any()))
            .thenReturn(List.of(table));
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(invocation -> {
            Reservation r = invocation.getArgument(0);
            r.setId(1L);
            return r;
        });
        
        var result = reservationService.createReservation(request);
        
        assertNotNull(result);
        assertEquals(1L, result.id());
        assertEquals(4, result.numberOfGuests());
        assertEquals(ReservationStatus.PENDING, result.status());
        verify(reservationRepository, times(1)).save(any(Reservation.class));
    }
    
    @Test
    void testCreateReservation_CustomerNotFound() {
        when(customerRepository.findById(1L)).thenReturn(Optional.empty());
        
        assertThrows(ResourceNotFoundException.class, () -> {
            reservationService.createReservation(request);
        });
        
        verify(reservationRepository, never()).save(any());
    }
    
    @Test
    void testCreateReservation_RestaurantNotFound() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(restaurantRepository.findById(1L)).thenReturn(Optional.empty());
        
        assertThrows(ResourceNotFoundException.class, () -> {
            reservationService.createReservation(request);
        });
        
        verify(reservationRepository, never()).save(any());
    }
    
    @Test
    void testCreateReservation_PastDateTime() {
        CreateReservationRequest pastRequest = new CreateReservationRequest(
            1L, 1L, LocalDateTime.now().minusDays(1), 4, null
        );
        
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));
        
        assertThrows(BusinessRuleException.class, () -> {
            reservationService.createReservation(pastRequest);
        });
        
        verify(reservationRepository, never()).save(any());
    }
    
    @Test
    void testCreateReservation_NoAvailableTables() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));
        when(tableRepository.findAvailableTables(any(), any(), any()))
            .thenReturn(List.of());
        
        assertThrows(BusinessRuleException.class, () -> {
            reservationService.createReservation(request);
        });
        
        verify(reservationRepository, never()).save(any());
    }
    
    @Test
    void testCancelReservation_Success() {
        Reservation reservation = new Reservation(customer, table, 
            LocalDateTime.now().plusDays(1), 4);
        reservation.setId(1L);
        reservation.setStatus(ReservationStatus.CONFIRMED);
        
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));
        when(reservationRepository.save(any(Reservation.class))).thenReturn(reservation);
        
        var result = reservationService.cancelReservation(1L);
        
        assertNotNull(result);
        assertEquals(ReservationStatus.CANCELLED, result.status());
        verify(reservationRepository, times(1)).save(reservation);
    }
    
    @Test
    void testCancelReservation_AlreadyCancelled() {
        Reservation reservation = new Reservation(customer, table, 
            LocalDateTime.now().plusDays(1), 4);
        reservation.setId(1L);
        reservation.setStatus(ReservationStatus.CANCELLED);
        
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));
        
        assertThrows(BusinessRuleException.class, () -> {
            reservationService.cancelReservation(1L);
        });
    }
}

