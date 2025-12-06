package com.restaurant.service;

import com.restaurant.dto.CreateReservationRequest;
import com.restaurant.dto.ReservationResponse;
import com.restaurant.exception.ConflictException;
import com.restaurant.exception.ResourceNotFoundException;
import com.restaurant.exception.ValidationException;
import com.restaurant.model.*;
import com.restaurant.repository.CustomerRepository;
import com.restaurant.repository.ReservationRepository;
import com.restaurant.repository.RestaurantRepository;
import com.restaurant.repository.RestaurantTableRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@SuppressWarnings("null")

/**
 * Unit tests for ReservationService.
 * Tests all business rules and edge cases.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ReservationService Unit Tests")
class ReservationServiceTest {

    @Mock
    private ReservationRepository reservationRepository;
    
    @Mock
    private CustomerRepository customerRepository;
    
    @Mock
    private RestaurantTableRepository tableRepository;
    
    @Mock
    private RestaurantRepository restaurantRepository;
    
    @InjectMocks
    private ReservationService reservationService;
    
    private Customer testCustomer;
    private Restaurant testRestaurant;
    private RestaurantTable testTable;
    private CreateReservationRequest validRequest;
    
    @BeforeEach
    void setUp() {
        // Create test data
        testCustomer = new Customer("John Doe", "john@example.com", "+123456789");
        testCustomer.setId(1L);
        
        testRestaurant = new Restaurant("Test Restaurant", "123 Main St", "+987654321", 
                                      LocalTime.of(12, 0), LocalTime.of(22, 0));
        testRestaurant.setId(1L);
        
        testTable = new RestaurantTable("T1", 4);
        testTable.setId(1L);
        testTable.setRestaurant(testRestaurant);
        
        validRequest = new CreateReservationRequest();
        validRequest.setCustomerId(1L);
        validRequest.setTableId(1L);
        validRequest.setReservationDate(LocalDate.now().plusDays(1));
        validRequest.setReservationTime(LocalTime.of(18, 0));
        validRequest.setNumberOfGuests(2);
        validRequest.setSpecialRequests("Window table preferred");
    }
    
    @Test
    @DisplayName("Should create reservation successfully with valid data")
    void createReservation_ValidData_Success() {
        // Given
        when(customerRepository.findById(1L)).thenReturn(Optional.of(testCustomer));
        when(tableRepository.findById(1L)).thenReturn(Optional.of(testTable));
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(testRestaurant));
        when(reservationRepository.existsConflictingActiveReservation(anyLong(), any(), any()))
                .thenReturn(false);
        
        Reservation savedReservation = new Reservation(testCustomer, testTable, 
                validRequest.getReservationDate(), validRequest.getReservationTime(), 
                validRequest.getNumberOfGuests());
        savedReservation.setId(1L);
        savedReservation.setSpecialRequests(validRequest.getSpecialRequests());
        
        when(reservationRepository.save(any(Reservation.class))).thenReturn(savedReservation);
        
        // When
        ReservationResponse response = reservationService.createReservation(validRequest);
        
        // Then
        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals(testCustomer.getName(), response.getCustomerName());
        assertEquals(testTable.getTableNumber(), response.getTableNumber());
        assertEquals(validRequest.getReservationDate(), response.getReservationDate());
        assertEquals(validRequest.getReservationTime(), response.getReservationTime());
        assertEquals(validRequest.getNumberOfGuests(), response.getNumberOfGuests());
        assertEquals(ReservationStatus.PENDING, response.getStatus());
        
        verify(reservationRepository).save(any(Reservation.class));
    }
    
    @Test
    @DisplayName("Should throw ConflictException when table is already booked")
    void createReservation_TableAlreadyBooked_ThrowsConflictException() {
        // Given
        when(customerRepository.findById(1L)).thenReturn(Optional.of(testCustomer));
        when(tableRepository.findById(1L)).thenReturn(Optional.of(testTable));
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(testRestaurant));
        when(reservationRepository.existsConflictingActiveReservation(anyLong(), any(), any()))
                .thenReturn(true);
        
        // When & Then
        ConflictException exception = assertThrows(ConflictException.class,
                () -> reservationService.createReservation(validRequest));
        
        assertEquals("This time slot is already booked for the table", exception.getMessage());
        verify(reservationRepository, never()).save(any());
    }
    
    @Test
    @DisplayName("Should throw ValidationException when booking past date")
    void createReservation_PastDateTime_ThrowsValidationException() {
        // Given
        validRequest.setReservationDate(LocalDate.now().minusDays(1));
        validRequest.setReservationTime(LocalTime.of(18, 0));
        
        when(customerRepository.findById(1L)).thenReturn(Optional.of(testCustomer));
        when(tableRepository.findById(1L)).thenReturn(Optional.of(testTable));
        
        // When & Then
        ValidationException exception = assertThrows(ValidationException.class,
                () -> reservationService.createReservation(validRequest));
        
        assertEquals("Cannot book a past time slot", exception.getMessage());
        verify(reservationRepository, never()).save(any());
    }
    
    @Test
    @DisplayName("Should throw ValidationException when exceeding table capacity")
    void createReservation_ExceedsCapacity_ThrowsValidationException() {
        // Given
        validRequest.setNumberOfGuests(6); // Table capacity is 4
        
        when(customerRepository.findById(1L)).thenReturn(Optional.of(testCustomer));
        when(tableRepository.findById(1L)).thenReturn(Optional.of(testTable));
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(testRestaurant));
        
        // When & Then
        ValidationException exception = assertThrows(ValidationException.class,
                () -> reservationService.createReservation(validRequest));
        
        assertEquals("Number of guests exceeds table capacity", exception.getMessage());
        verify(reservationRepository, never()).save(any());
    }
    
    @Test
    @DisplayName("Should throw ValidationException when booking outside opening hours")
    void createReservation_OutsideOpeningHours_ThrowsValidationException() {
        // Given
        validRequest.setReservationTime(LocalTime.of(23, 0)); // Restaurant closes at 22:00
        
        when(customerRepository.findById(1L)).thenReturn(Optional.of(testCustomer));
        when(tableRepository.findById(1L)).thenReturn(Optional.of(testTable));
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(testRestaurant));
        
        // When & Then
        ValidationException exception = assertThrows(ValidationException.class,
                () -> reservationService.createReservation(validRequest));
        
        assertEquals("Reservation time is outside opening hours", exception.getMessage());
        verify(reservationRepository, never()).save(any());
    }
    
    @Test
    @DisplayName("Should throw ResourceNotFoundException when customer not found")
    void createReservation_CustomerNotFound_ThrowsResourceNotFoundException() {
        // Given
        when(customerRepository.findById(1L)).thenReturn(Optional.empty());
        
        // When & Then
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> reservationService.createReservation(validRequest));
        
        assertEquals("Customer not found with id: 1", exception.getMessage());
        verify(reservationRepository, never()).save(any());
    }
    
    @Test
    @DisplayName("Should throw ResourceNotFoundException when table not found")
    void createReservation_TableNotFound_ThrowsResourceNotFoundException() {
        // Given
        when(customerRepository.findById(1L)).thenReturn(Optional.of(testCustomer));
        when(tableRepository.findById(1L)).thenReturn(Optional.empty());
        
        // When & Then
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> reservationService.createReservation(validRequest));
        
        assertEquals("Table not found with id: 1", exception.getMessage());
        verify(reservationRepository, never()).save(any());
    }
    
    @Test
    @DisplayName("Should cancel PENDING reservation successfully")
    void cancelReservation_PendingStatus_Success() {
        // Given
        Reservation reservation = new Reservation(testCustomer, testTable, 
                LocalDate.now().plusDays(1), LocalTime.of(18, 0), 2);
        reservation.setId(1L);
        reservation.setStatus(ReservationStatus.PENDING);
        
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(invocation -> {
            Reservation saved = invocation.getArgument(0);
            saved.setStatus(ReservationStatus.CANCELLED);
            return saved;
        });
        
        // When
        ReservationResponse response = reservationService.cancelReservation(1L);
        
        // Then
        assertEquals(ReservationStatus.CANCELLED, response.getStatus());
        verify(reservationRepository).save(reservation);
    }
    
    @Test
    @DisplayName("Should cancel CONFIRMED reservation successfully")
    void cancelReservation_ConfirmedStatus_Success() {
        // Given
        Reservation reservation = new Reservation(testCustomer, testTable, 
                LocalDate.now().plusDays(1), LocalTime.of(18, 0), 2);
        reservation.setId(1L);
        reservation.setStatus(ReservationStatus.CONFIRMED);
        
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(invocation -> {
            Reservation saved = invocation.getArgument(0);
            saved.setStatus(ReservationStatus.CANCELLED);
            return saved;
        });
        
        // When
        ReservationResponse response = reservationService.cancelReservation(1L);
        
        // Then
        assertEquals(ReservationStatus.CANCELLED, response.getStatus());
    }
    
    @Test
    @DisplayName("Should throw ConflictException when trying to cancel COMPLETED reservation")
    void cancelReservation_CompletedStatus_ThrowsConflictException() {
        // Given
        Reservation reservation = new Reservation(testCustomer, testTable, 
                LocalDate.now().plusDays(1), LocalTime.of(18, 0), 2);
        reservation.setId(1L);
        reservation.setStatus(ReservationStatus.COMPLETED);
        
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));
        
        // When & Then
        ConflictException exception = assertThrows(ConflictException.class,
                () -> reservationService.cancelReservation(1L));
        
        assertEquals("Only PENDING or CONFIRMED reservations can be cancelled", 
                    exception.getMessage());
        verify(reservationRepository, never()).save(any());
    }
    
    @Test
    @DisplayName("Should confirm PENDING reservation successfully")
    void confirmReservation_PendingStatus_Success() {
        // Given
        Reservation reservation = new Reservation(testCustomer, testTable, 
                LocalDate.now().plusDays(1), LocalTime.of(18, 0), 2);
        reservation.setId(1L);
        reservation.setStatus(ReservationStatus.PENDING);
        
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(invocation -> {
            Reservation saved = invocation.getArgument(0);
            saved.setStatus(ReservationStatus.CONFIRMED);
            return saved;
        });
        
        // When
        ReservationResponse response = reservationService.confirmReservation(1L);
        
        // Then
        assertEquals(ReservationStatus.CONFIRMED, response.getStatus());
        verify(reservationRepository).save(reservation);
    }
}