package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.CreateReservationRequest;
import com.restaurant.reservation_api.dto.response.ReservationResponse;
import com.restaurant.reservation_api.exception.ConflictException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.model.*;
import com.restaurant.reservation_api.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.*;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private RestaurantTableRepository tableRepository;

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private ReservationService reservationService;

    private Customer customer;
    private RestaurantTable table;
    private Restaurant restaurant;
    private CreateReservationRequest request;

    @BeforeEach
    void setUp() {
        restaurant = new Restaurant();
        restaurant.setId(1L);
        restaurant.setName("Test Restaurant");
        restaurant.setOpeningTime(LocalTime.of(11, 30));
        restaurant.setClosingTime(LocalTime.of(22, 0));

        table = new RestaurantTable();
        table.setId(1L);
        table.setTableNumber(1);
        table.setCapacity(4);
        table.setRestaurant(restaurant);

        customer = new Customer();
        customer.setId(1L);
        customer.setName("John Doe");
        customer.setEmail("john@example.com");
        customer.setPhone("1234567890");

        request = new CreateReservationRequest(
                1L, 1L, LocalDate.now().plusDays(1), 
                LocalTime.of(18, 0), 4);
    }

    @Test
    void createReservation_Success() {
        // Arrange
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(tableRepository.findById(1L)).thenReturn(Optional.of(table));
        when(reservationRepository.existsByTableAndDateAndTimeOverlap(
                any(), any(), any(), any())).thenReturn(false);
        
        Reservation savedReservation = new Reservation();
        savedReservation.setId(1L);
        savedReservation.setDate(request.date());
        savedReservation.setStartTime(request.startTime());
        savedReservation.setEndTime(request.startTime().plusHours(2));
        savedReservation.setGuestCount(request.guestCount());
        savedReservation.setStatus(ReservationStatus.CONFIRMED);
        savedReservation.setCustomer(customer);
        savedReservation.setTable(table);
        
        when(reservationRepository.save(any())).thenReturn(savedReservation);

        // Act
        ReservationResponse result = reservationService.createReservation(request);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.id());
        assertEquals(ReservationStatus.CONFIRMED, result.status());
        verify(reservationRepository, times(1)).save(any());
    }

    @Test
    void createReservation_TableNotFound() {
        // Arrange
        when(tableRepository.findById(1L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, 
            () -> reservationService.createReservation(request));
    }

    @Test
    void createReservation_CustomerNotFound() {
        // Arrange
        when(tableRepository.findById(1L)).thenReturn(Optional.of(table));
        when(customerRepository.findById(1L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, 
            () -> reservationService.createReservation(request));
    }

    @Test
    void createReservation_Conflict_TableAlreadyBooked() {
        // Arrange
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(tableRepository.findById(1L)).thenReturn(Optional.of(table));
        when(reservationRepository.existsByTableAndDateAndTimeOverlap(
                any(), any(), any(), any())).thenReturn(true);

        // Act & Assert
        assertThrows(ConflictException.class, 
            () -> reservationService.createReservation(request));
    }

    @Test
    void createReservation_Conflict_ExceedsCapacity() {
        // Arrange
        request = new CreateReservationRequest(
                1L, 1L, LocalDate.now().plusDays(1), 
                LocalTime.of(18, 0), 10); // 10 guests, table capacity is 4
        
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(tableRepository.findById(1L)).thenReturn(Optional.of(table));

        // Act & Assert
        assertThrows(ConflictException.class, 
            () -> reservationService.createReservation(request));
    }

    @Test
    void getReservationById_Success() {
        // Arrange
        Reservation reservation = new Reservation();
        reservation.setId(1L);
        reservation.setCustomer(customer);
        reservation.setTable(table);
        reservation.setDate(request.date());
        reservation.setStartTime(request.startTime());
        reservation.setEndTime(request.startTime().plusHours(2));
        reservation.setGuestCount(4);
        reservation.setStatus(ReservationStatus.CONFIRMED);
        
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));

        // Act
        ReservationResponse result = reservationService.getReservationById(1L);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.id());
        assertEquals(ReservationStatus.CONFIRMED, result.status());
    }

    @Test
    void getReservationById_NotFound() {
        // Arrange
        when(reservationRepository.findById(1L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, 
            () -> reservationService.getReservationById(1L));
    }

    @Test
    void cancelReservation_Success() {
        // Arrange
        Reservation reservation = new Reservation();
        reservation.setId(1L);
        reservation.setCustomer(customer);
        reservation.setTable(table);
        reservation.setDate(request.date());
        reservation.setStartTime(request.startTime());
        reservation.setEndTime(request.startTime().plusHours(2));
        reservation.setGuestCount(4);
        reservation.setStatus(ReservationStatus.CONFIRMED);
        
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));

        // Act
        reservationService.cancelReservation(1L);

        // Assert
        assertEquals(ReservationStatus.CANCELLED, reservation.getStatus());
    }

    @Test
    void cancelReservation_AlreadyCancelled() {
        // Arrange
        Reservation reservation = new Reservation();
        reservation.setId(1L);
        reservation.setCustomer(customer);
        reservation.setTable(table);
        reservation.setDate(request.date());
        reservation.setStartTime(request.startTime());
        reservation.setEndTime(request.startTime().plusHours(2));
        reservation.setGuestCount(4);
        reservation.setStatus(ReservationStatus.CANCELLED);
        
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));

        // Act & Assert
        assertThrows(ConflictException.class, 
            () -> reservationService.cancelReservation(1L));
    }
}
