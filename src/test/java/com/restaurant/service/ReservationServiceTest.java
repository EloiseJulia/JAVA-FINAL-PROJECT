package com.restaurant.service;

import com.restaurant.exception.ConflictException;
import com.restaurant.exception.ResourceNotFoundException;
import com.restaurant.exception.ValidationException;
import com.restaurant.model.Customer;
import com.restaurant.model.Reservation;
import com.restaurant.model.ReservationStatus;
import com.restaurant.model.Restaurant;
import com.restaurant.model.Table;
import com.restaurant.repository.ReservationRepository;
import com.restaurant.repository.TableRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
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
    private TableRepository tableRepository;
    
    @Mock
    private CustomerService customerService;
    
    @Mock
    private RestaurantService restaurantService;
    
    @InjectMocks
    private ReservationService reservationService;
    
    private Table testTable;
    private Customer testCustomer;
    private Restaurant testRestaurant;
    
    @BeforeEach
    void setUp() {
        testRestaurant = new Restaurant();
        testRestaurant.setId(1L);
        testRestaurant.setName("Test Restaurant");
        testRestaurant.setOpeningTime(LocalTime.of(12, 0));
        testRestaurant.setClosingTime(LocalTime.of(22, 0));
        
        testTable = new Table();
        testTable.setId(1L);
        testTable.setTableNumber(1);
        testTable.setCapacity(4);
        testTable.setRestaurant(testRestaurant);
        
        testCustomer = new Customer();
        testCustomer.setId(1L);
        testCustomer.setName("John Doe");
        testCustomer.setEmail("john@example.com");
    }
    
    @Test
    void shouldCreateReservationSuccessfully() {
        LocalDateTime futureTime = LocalDateTime.now().plusDays(1).withHour(18);
        
        when(tableRepository.findById(1L)).thenReturn(Optional.of(testTable));
        when(customerService.findCustomerById(1L)).thenReturn(testCustomer);
        when(restaurantService.findRestaurantById(1L)).thenReturn(testRestaurant);
        when(reservationRepository.findConflictingReservations(any(), any(), any(), any()))
            .thenReturn(new ArrayList<>());
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(invocation -> {
            Reservation r = invocation.getArgument(0);
            r.setId(1L);
            return r;
        });
        
        var request = new com.restaurant.dto.request.CreateReservationRequest(
            1L, 1L, futureTime, 2
        );
        
        var result = reservationService.createReservation(request);
        
        assertNotNull(result);
        assertEquals(1L, result.id());
        assertEquals(ReservationStatus.PENDING, result.status());
        verify(reservationRepository).save(any(Reservation.class));
    }
    
    @Test
    void shouldThrowExceptionWhenTableNotFound() {
        when(tableRepository.findById(999L)).thenReturn(Optional.empty());
        
        var request = new com.restaurant.dto.request.CreateReservationRequest(
            999L, 1L, LocalDateTime.now().plusDays(1), 2
        );
        
        assertThrows(ResourceNotFoundException.class, () -> {
            reservationService.createReservation(request);
        });
    }
    
    @Test
    void shouldThrowExceptionWhenExceedingCapacity() {
        when(tableRepository.findById(1L)).thenReturn(Optional.of(testTable));
        when(customerService.findCustomerById(1L)).thenReturn(testCustomer);
        
        var request = new com.restaurant.dto.request.CreateReservationRequest(
            1L, 1L, LocalDateTime.now().plusDays(1), 10
        );
        
        assertThrows(ValidationException.class, () -> {
            reservationService.createReservation(request);
        });
    }
    
    @Test
    void shouldThrowExceptionWhenBookingInPast() {
        LocalDateTime pastTime = LocalDateTime.now().minusDays(1);
        
        var request = new com.restaurant.dto.request.CreateReservationRequest(
            1L, 1L, pastTime, 2
        );
        
        assertThrows(ValidationException.class, () -> {
            reservationService.createReservation(request);
        });
    }
    
    @Test
    void shouldThrowExceptionWhenDoubleBooking() {
        LocalDateTime futureTime = LocalDateTime.now().plusDays(1).withHour(18);
        Reservation existingReservation = new Reservation();
        existingReservation.setId(1L);
        existingReservation.setStatus(ReservationStatus.CONFIRMED);
        
        when(tableRepository.findById(1L)).thenReturn(Optional.of(testTable));
        when(customerService.findCustomerById(1L)).thenReturn(testCustomer);
        when(restaurantService.findRestaurantById(1L)).thenReturn(testRestaurant);
        when(reservationRepository.findConflictingReservations(any(), any(), any(), any()))
            .thenReturn(List.of(existingReservation));
        
        var request = new com.restaurant.dto.request.CreateReservationRequest(
            1L, 1L, futureTime, 2
        );
        
        assertThrows(ConflictException.class, () -> {
            reservationService.createReservation(request);
        });
    }
    
    @Test
    void shouldCancelReservationSuccessfully() {
        Reservation reservation = new Reservation();
        reservation.setId(1L);
        reservation.setStatus(ReservationStatus.PENDING);
        reservation.setTable(testTable);
        reservation.setCustomer(testCustomer);
        
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));
        when(reservationRepository.save(any(Reservation.class))).thenReturn(reservation);
        
        var result = reservationService.cancelReservation(1L);
        
        assertEquals(ReservationStatus.CANCELLED, result.status());
        verify(reservationRepository).save(reservation);
    }
    
    @Test
    void shouldThrowExceptionWhenCancellingCompletedReservation() {
        Reservation reservation = new Reservation();
        reservation.setId(1L);
        reservation.setStatus(ReservationStatus.COMPLETED);
        
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));
        
        assertThrows(ConflictException.class, () -> {
            reservationService.cancelReservation(1L);
        });
    }
}

