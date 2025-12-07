package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.CreateReservationRequest;
import com.restaurant.reservation_api.dto.response.ReservationResponse;
import com.restaurant.reservation_api.exception.BadRequestException;
import com.restaurant.reservation_api.exception.ConflictException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.model.Customer;
import com.restaurant.reservation_api.model.Reservation;
import com.restaurant.reservation_api.model.Restaurant;
import com.restaurant.reservation_api.model.RestaurantTable;
import com.restaurant.reservation_api.model.enums.ReservationStatus;
import com.restaurant.reservation_api.repository.CustomerRepository;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.repository.RestaurantRepository;
import com.restaurant.reservation_api.repository.RestaurantTableRepository;
import com.restaurant.reservation_api.util.ResponseMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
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
    
    @Mock
    private ResponseMapper responseMapper;
    
    @InjectMocks
    private ReservationService reservationService;
    
    private Customer customer;
    private Restaurant restaurant;
    private RestaurantTable table;
    private Reservation reservation;
    private ReservationResponse reservationResponse;
    private CreateReservationRequest createRequest;
    
    @BeforeEach
    void setUp() {
        customer = new Customer("John Doe", "john@example.com", "+1234567890");
        customer.setId(1L);
        
        restaurant = new Restaurant("Test Restaurant", "123 Street", "+0987654321",
            LocalTime.of(11, 0), LocalTime.of(22, 0));
        restaurant.setId(1L);
        
        table = new RestaurantTable(101, 4, restaurant);
        table.setId(1L);
        
        reservation = new Reservation(
            LocalDate.now().plusDays(1),
            LocalTime.of(19, 0),
            2,
            customer,
            table,
            restaurant
        );
        reservation.setId(1L);
        
        reservationResponse = ReservationResponse.builder()
            .id(1L)
            .date(reservation.getDate())
            .time(reservation.getTime())
            .numberOfGuests(2)
            .status("PENDING")
            .customerId(1L)
            .customerName("John Doe")
            .restaurantId(1L)
            .restaurantName("Test Restaurant")
            .tableId(1L)
            .tableNumber(101)
            .tableCapacity(4)
            .build();
        
        createRequest = new CreateReservationRequest();
        createRequest.setCustomerId(1L);
        createRequest.setRestaurantId(1L);
        createRequest.setTableId(1L);
        createRequest.setDate(LocalDate.now().plusDays(1));
        createRequest.setTime(LocalTime.of(19, 0));
        createRequest.setNumberOfGuests(2);
    }
    
    @Test
    void createReservation_ShouldCreateReservation_WhenAllValid() {
        // Arrange
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));
        when(tableRepository.findById(1L)).thenReturn(Optional.of(table));
        when(reservationRepository.findConflictingReservations(anyLong(), any(), any(), any(), any()))
            .thenReturn(Collections.emptyList());
        when(reservationRepository.save(any(Reservation.class))).thenReturn(reservation);
        when(responseMapper.mapToReservationResponse(reservation)).thenReturn(reservationResponse);
        
        // Act
        ReservationResponse result = reservationService.createReservation(createRequest);
        
        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getNumberOfGuests()).isEqualTo(2);
        
        verify(customerRepository).findById(1L);
        verify(restaurantRepository).findById(1L);
        verify(tableRepository).findById(1L);
        verify(reservationRepository).findConflictingReservations(anyLong(), any(), any(), any(), any());
        verify(reservationRepository).save(any(Reservation.class));
        verify(responseMapper).mapToReservationResponse(reservation);
    }
    
    @Test
    void createReservation_ShouldThrowNotFoundException_WhenCustomerNotFound() {
        // Arrange
        when(customerRepository.findById(99L)).thenReturn(Optional.empty());
        createRequest.setCustomerId(99L);
        
        // Act & Assert
        assertThatThrownBy(() -> reservationService.createReservation(createRequest))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessageContaining("Customer not found");
        
        verify(customerRepository).findById(99L);
        verifyNoInteractions(restaurantRepository, tableRepository, reservationRepository);
    }
    
    @Test
    void createReservation_ShouldThrowBadRequestException_WhenCapacityExceeded() {
        // Arrange
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));
        when(tableRepository.findById(1L)).thenReturn(Optional.of(table));
        createRequest.setNumberOfGuests(10); // Table capacity is 4
        
        // Act & Assert
        assertThatThrownBy(() -> reservationService.createReservation(createRequest))
            .isInstanceOf(BadRequestException.class)
            .hasMessageContaining("Number of guests (10) exceeds table capacity (4)");
        
        verify(customerRepository).findById(1L);
        verify(restaurantRepository).findById(1L);
        verify(tableRepository).findById(1L);
        verify(reservationRepository, never()).findConflictingReservations(any(), any(), any(), any(), any());
        verify(reservationRepository, never()).save(any());
    }
    
    @Test
    void createReservation_ShouldThrowBadRequestException_WhenPastDate() {
        // Arrange
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));
        when(tableRepository.findById(1L)).thenReturn(Optional.of(table));
        createRequest.setDate(LocalDate.now().minusDays(1)); // Past date
        
        // Act & Assert
        assertThatThrownBy(() -> reservationService.createReservation(createRequest))
            .isInstanceOf(BadRequestException.class)
            .hasMessageContaining("Cannot make reservations in the past");
        
        verify(customerRepository).findById(1L);
        verify(restaurantRepository).findById(1L);
        verify(tableRepository).findById(1L);
        verify(reservationRepository, never()).findConflictingReservations(any(), any(), any(), any(), any());
        verify(reservationRepository, never()).save(any());
    }
    
    @Test
    void createReservation_ShouldThrowBadRequestException_WhenOutsideOpeningHours() {
        // Arrange
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));
        when(tableRepository.findById(1L)).thenReturn(Optional.of(table));
        createRequest.setTime(LocalTime.of(23, 0)); // Restaurant closes at 22:00
        
        // Act & Assert
        assertThatThrownBy(() -> reservationService.createReservation(createRequest))
            .isInstanceOf(BadRequestException.class)
            .hasMessageContaining("Reservation time is outside restaurant opening hours");
        
        verify(customerRepository).findById(1L);
        verify(restaurantRepository).findById(1L);
        verify(tableRepository).findById(1L);
        verify(reservationRepository, never()).findConflictingReservations(any(), any(), any(), any(), any());
        verify(reservationRepository, never()).save(any());
    }
    
    @Test
    void createReservation_ShouldThrowConflictException_WhenDoubleBooking() {
        // Arrange
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));
        when(tableRepository.findById(1L)).thenReturn(Optional.of(table));
        when(reservationRepository.findConflictingReservations(anyLong(), any(), any(), any(), any()))
            .thenReturn(Collections.singletonList(reservation));
        
        // Act & Assert
        assertThatThrownBy(() -> reservationService.createReservation(createRequest))
            .isInstanceOf(ConflictException.class)
            .hasMessageContaining("The selected table is already booked");
        
        verify(customerRepository).findById(1L);
        verify(restaurantRepository).findById(1L);
        verify(tableRepository).findById(1L);
        verify(reservationRepository).findConflictingReservations(anyLong(), any(), any(), any(), any());
        verify(reservationRepository, never()).save(any());
    }
    
    @Test
    void getReservationById_ShouldReturnReservation_WhenExists() {
        // Arrange
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));
        when(responseMapper.mapToReservationResponse(reservation)).thenReturn(reservationResponse);
        
        // Act
        ReservationResponse result = reservationService.getReservationById(1L);
        
        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        
        verify(reservationRepository).findById(1L);
        verify(responseMapper).mapToReservationResponse(reservation);
    }
    
    @Test
    void getReservationById_ShouldThrowNotFoundException_WhenNotExists() {
        // Arrange
        when(reservationRepository.findById(99L)).thenReturn(Optional.empty());
        
        // Act & Assert
        assertThatThrownBy(() -> reservationService.getReservationById(99L))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessageContaining("Reservation not found");
        
        verify(reservationRepository).findById(99L);
        verify(responseMapper, never()).mapToReservationResponse(any());
    }
    
    @Test
    void getReservationsByCustomerId_ShouldReturnReservations_WhenCustomerExists() {
        // Arrange
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(reservationRepository.findByCustomerId(1L)).thenReturn(Collections.singletonList(reservation));
        when(responseMapper.mapToReservationResponse(reservation)).thenReturn(reservationResponse);
        
        // Act
        List<ReservationResponse> result = reservationService.getReservationsByCustomerId(1L);
        
        // Assert
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getId()).isEqualTo(1L);
        
        verify(customerRepository).findById(1L);
        verify(reservationRepository).findByCustomerId(1L);
        verify(responseMapper).mapToReservationResponse(reservation);
    }
    
    @Test
    void cancelReservation_ShouldCancelReservation_WhenStatusIsPending() {
        // Arrange
        reservation.setStatus(ReservationStatus.PENDING);
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));
        when(reservationRepository.save(reservation)).thenReturn(reservation);
        reservationResponse.setStatus("CANCELLED");
        when(responseMapper.mapToReservationResponse(reservation)).thenReturn(reservationResponse);
        
        // Act
        ReservationResponse result = reservationService.cancelReservation(1L);
        
        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getStatus()).isEqualTo("CANCELLED");
        
        verify(reservationRepository).findById(1L);
        verify(reservationRepository).save(reservation);
        verify(responseMapper).mapToReservationResponse(reservation);
    }
    
    @Test
    void cancelReservation_ShouldThrowConflictException_WhenAlreadyCancelled() {
        // Arrange
        reservation.setStatus(ReservationStatus.CANCELLED);
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));
        
        // Act & Assert
        assertThatThrownBy(() -> reservationService.cancelReservation(1L))
            .isInstanceOf(ConflictException.class)
            .hasMessageContaining("Reservation is already cancelled");
        
        verify(reservationRepository).findById(1L);
        verify(reservationRepository, never()).save(any());
    }
}