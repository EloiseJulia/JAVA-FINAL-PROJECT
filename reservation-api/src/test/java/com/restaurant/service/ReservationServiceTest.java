package com.restaurant.service;

import com.restaurant.dto.request.CreateReservationRequest;
import com.restaurant.dto.response.ReservationResponse;
import com.restaurant.exception.ConflictException;
import com.restaurant.exception.ResourceNotFoundException;
import com.restaurant.exception.ValidationException;
import com.restaurant.model.*;
import com.restaurant.repository.ReservationRepository;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for ReservationService.
 * Tests business rules and service layer logic.
 */
@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private RestaurantService restaurantService;

    @Mock
    private CustomerService customerService;

    @InjectMocks
    private ReservationService reservationService;

    private Customer testCustomer;
    private Restaurant testRestaurant;
    private RestaurantTable testTable;
    private Reservation testReservation;

    @BeforeEach
    void setUp() {
        // Setup test customer
        testCustomer = new Customer();
        testCustomer.setId(1L);
        testCustomer.setName("Test Customer");
        testCustomer.setEmail("test@example.com");
        testCustomer.setPhone("1234567890");

        // Setup test restaurant
        testRestaurant = new Restaurant();
        testRestaurant.setId(1L);
        testRestaurant.setName("Test Restaurant");
        testRestaurant.setOpeningTime(LocalTime.of(10, 0));
        testRestaurant.setClosingTime(LocalTime.of(22, 0));

        // Setup test table
        testTable = new RestaurantTable();
        testTable.setId(1L);
        testTable.setTableNumber("T01");
        testTable.setCapacity(4);
        testTable.setRestaurant(testRestaurant);

        // Setup test reservation
        testReservation = new Reservation();
        testReservation.setId(1L);
        testReservation.setCustomer(testCustomer);
        testReservation.setTable(testTable);
        testReservation.setReservationDate(LocalDate.now().plusDays(1));
        testReservation.setReservationTime(LocalTime.of(18, 0));
        testReservation.setNumberOfGuests(2);
        testReservation.setStatus(ReservationStatus.PENDING);
    }

    @Test
    @DisplayName("Should create reservation successfully")
    void shouldCreateReservationSuccessfully() {
        // Given
        CreateReservationRequest request = new CreateReservationRequest();
        request.setCustomerId(1L);
        request.setTableId(1L);
        request.setReservationDate(LocalDate.now().plusDays(1));
        request.setReservationTime(LocalTime.of(18, 0));
        request.setNumberOfGuests(2);

        when(customerService.findCustomerById(1L)).thenReturn(testCustomer);
        when(restaurantService.findTableById(1L)).thenReturn(testTable);
        when(reservationRepository.existsActiveReservation(any(), any(), any())).thenReturn(false);
        when(reservationRepository.save(any(Reservation.class))).thenReturn(testReservation);

        // When
        ReservationResponse response = reservationService.createReservation(request);

        // Then
        assertNotNull(response);
        assertEquals(1L, response.getCustomerId());
        verify(reservationRepository).save(any(Reservation.class));
    }

    @Test
    @DisplayName("Should throw exception when table is already booked (double-booking)")
    void shouldThrowExceptionWhenDoubleBooking() {
        // Given
        CreateReservationRequest request = new CreateReservationRequest();
        request.setCustomerId(1L);
        request.setTableId(1L);
        request.setReservationDate(LocalDate.now().plusDays(1));
        request.setReservationTime(LocalTime.of(18, 0));
        request.setNumberOfGuests(2);

        when(customerService.findCustomerById(1L)).thenReturn(testCustomer);
        when(restaurantService.findTableById(1L)).thenReturn(testTable);
        when(reservationRepository.existsActiveReservation(any(), any(), any())).thenReturn(true);

        // When & Then
        ConflictException exception = assertThrows(ConflictException.class,
                () -> reservationService.createReservation(request));

        assertTrue(exception.getMessage().contains("already booked"));
        verify(reservationRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw exception when booking in the past")
    void shouldThrowExceptionWhenBookingInPast() {
        // Given
        CreateReservationRequest request = new CreateReservationRequest();
        request.setCustomerId(1L);
        request.setTableId(1L);
        request.setReservationDate(LocalDate.now().minusDays(1));
        request.setReservationTime(LocalTime.of(18, 0));
        request.setNumberOfGuests(2);

        when(customerService.findCustomerById(1L)).thenReturn(testCustomer);
        when(restaurantService.findTableById(1L)).thenReturn(testTable);

        // When & Then
        ValidationException exception = assertThrows(ValidationException.class,
                () -> reservationService.createReservation(request));

        assertTrue(exception.getMessage().contains("past"));
    }

    @Test
    @DisplayName("Should throw exception when guests exceed table capacity")
    void shouldThrowExceptionWhenExceedingCapacity() {
        // Given
        CreateReservationRequest request = new CreateReservationRequest();
        request.setCustomerId(1L);
        request.setTableId(1L);
        request.setReservationDate(LocalDate.now().plusDays(1));
        request.setReservationTime(LocalTime.of(18, 0));
        request.setNumberOfGuests(10); // Table capacity is 4

        when(customerService.findCustomerById(1L)).thenReturn(testCustomer);
        when(restaurantService.findTableById(1L)).thenReturn(testTable);

        // When & Then
        ValidationException exception = assertThrows(ValidationException.class,
                () -> reservationService.createReservation(request));

        assertTrue(exception.getMessage().contains("exceeds table capacity"));
    }

    @Test
    @DisplayName("Should throw exception when booking outside opening hours")
    void shouldThrowExceptionWhenOutsideOpeningHours() {
        // Given
        CreateReservationRequest request = new CreateReservationRequest();
        request.setCustomerId(1L);
        request.setTableId(1L);
        request.setReservationDate(LocalDate.now().plusDays(1));
        request.setReservationTime(LocalTime.of(8, 0)); // Restaurant opens at 10:00
        request.setNumberOfGuests(2);

        when(customerService.findCustomerById(1L)).thenReturn(testCustomer);
        when(restaurantService.findTableById(1L)).thenReturn(testTable);

        // When & Then
        ValidationException exception = assertThrows(ValidationException.class,
                () -> reservationService.createReservation(request));

        assertTrue(exception.getMessage().contains("opens at"));
    }

    @Test
    @DisplayName("Should cancel pending reservation successfully")
    void shouldCancelPendingReservationSuccessfully() {
        // Given
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(testReservation));
        when(reservationRepository.save(any(Reservation.class))).thenReturn(testReservation);

        // When
        ReservationResponse response = reservationService.cancelReservation(1L);

        // Then
        verify(reservationRepository).save(any(Reservation.class));
    }

    @Test
    @DisplayName("Should throw exception when cancelling completed reservation")
    void shouldThrowExceptionWhenCancellingCompletedReservation() {
        // Given
        testReservation.setStatus(ReservationStatus.COMPLETED);
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(testReservation));

        // When & Then
        ConflictException exception = assertThrows(ConflictException.class,
                () -> reservationService.cancelReservation(1L));

        assertTrue(exception.getMessage().contains("completed"));
        verify(reservationRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw exception when reservation not found")
    void shouldThrowExceptionWhenReservationNotFound() {
        // Given
        when(reservationRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(ResourceNotFoundException.class,
                () -> reservationService.getReservationById(999L));
    }

    @Test
    @DisplayName("Should confirm pending reservation successfully")
    void shouldConfirmPendingReservationSuccessfully() {
        // Given
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(testReservation));
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(invocation -> {
            Reservation saved = invocation.getArgument(0);
            saved.setStatus(ReservationStatus.CONFIRMED);
            return saved;
        });

        // When
        ReservationResponse response = reservationService.confirmReservation(1L);

        // Then
        verify(reservationRepository).save(any(Reservation.class));
    }

    @Test
    @DisplayName("Should throw exception when confirming non-pending reservation")
    void shouldThrowExceptionWhenConfirmingNonPendingReservation() {
        // Given
        testReservation.setStatus(ReservationStatus.CANCELLED);
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(testReservation));

        // When & Then
        ConflictException exception = assertThrows(ConflictException.class,
                () -> reservationService.confirmReservation(1L));

        assertTrue(exception.getMessage().contains("Cannot confirm"));
    }
}
