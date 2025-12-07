package com.restaurant.reservation_api.service;

import com.restaurant.dto.request.CreateReservationRequest;
import com.restaurant.dto.response.ReservationResponse;
import com.restaurant.exception.ConflictException;
import com.restaurant.exception.ValidationException;
import com.restaurant.model.entity.*;
import com.restaurant.model.enums.ReservationStatus;
import com.restaurant.repository.*;
import com.restaurant.service.ReservationService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    private static final Long TEST_CUSTOMER_ID = 1L;
    private static final Long TEST_TABLE_ID = 1L;
    private static final Long TEST_RESTAURANT_ID = 1L;
    private static final Long TEST_RESERVATION_ID = 1L;
    
    private static final Integer TABLE_CAPACITY = 4;
    private static final Integer VALID_GUESTS = 2;
    private static final Integer EXCEEDING_GUESTS = 6;
    
    private static final LocalTime OPENING_TIME = LocalTime.of(11, 0);
    private static final LocalTime CLOSING_TIME = LocalTime.of(22, 0);
    private static final LocalTime RESERVATION_TIME = LocalTime.of(18, 0);
    
    private static final LocalDate TOMORROW = LocalDate.now().plusDays(1);
    
    private static final String CUSTOMER_NAME = "Test Customer";
    private static final String CUSTOMER_EMAIL = "test@example.com";
    private static final String CUSTOMER_PHONE = "+861234567890";
    private static final String RESTAURANT_NAME = "Test Restaurant";
    private static final Integer TABLE_NUMBER = 1;

    @Mock
    private ReservationRepository reservationRepository;
    
    @Mock
    private RestaurantTableRepository tableRepository;
    
    @Mock
    private CustomerRepository customerRepository;
    
    @Mock
    private RestaurantRepository restaurantRepository;
    
    @InjectMocks
    private ReservationService reservationService;
    
    private Restaurant restaurant;
    private RestaurantTable table;
    private Customer customer;
    
    @BeforeEach
    void setUp() {
        restaurant = new Restaurant();
        restaurant.setId(TEST_RESTAURANT_ID);
        restaurant.setName(RESTAURANT_NAME);
        restaurant.setOpeningTime(OPENING_TIME);
        restaurant.setClosingTime(CLOSING_TIME);
                
        table = new RestaurantTable();
        table.setId(TEST_TABLE_ID);
        table.setTableNumber(TABLE_NUMBER);
        table.setCapacity(TABLE_CAPACITY);
        table.setRestaurant(restaurant);
                
        customer = new Customer();
        customer.setId(TEST_CUSTOMER_ID);
        customer.setName(CUSTOMER_NAME);
        customer.setEmail(CUSTOMER_EMAIL);
        customer.setPhone(CUSTOMER_PHONE);
    }
    
    @SuppressWarnings("null")
    @Test
    void shouldCreateReservationSuccessfully() {
        CreateReservationRequest request = new CreateReservationRequest();
        request.setReservationDate(TOMORROW);
        request.setReservationTime(RESERVATION_TIME);
        request.setNumberOfGuests(VALID_GUESTS);
        request.setCustomerId(TEST_CUSTOMER_ID);
        request.setTableId(TEST_TABLE_ID);

        when(customerRepository.findById(anyLong())).thenReturn(Optional.of(customer));
        when(tableRepository.findById(anyLong())).thenReturn(Optional.of(table));
        when(reservationRepository.findConflictingReservations(
                anyLong(), any(), any(), any(), anyList()))
                .thenReturn(List.of());

        Reservation dummy = new Reservation();
        dummy.setId(TEST_RESERVATION_ID);
        dummy.setReservationDate(TOMORROW);
        dummy.setReservationTime(RESERVATION_TIME);
        dummy.setNumberOfGuests(VALID_GUESTS);
        dummy.setStatus(ReservationStatus.PENDING);
        dummy.setCustomer(customer);
        dummy.setTable(table);        
        
        when(reservationRepository.save(any(Reservation.class))).thenReturn(dummy);
        ReservationResponse result = reservationService.createReservation(request);
        assertNotNull(result);
        assertEquals(TEST_RESERVATION_ID, result.getId());
        assertEquals(ReservationStatus.PENDING, result.getStatus());
        verify(reservationRepository).save(any(Reservation.class));
    }
    
    @Test
    void shouldThrowExceptionWhenTableAlreadyBooked() {
        // Given
        CreateReservationRequest request = new CreateReservationRequest();
        request.setReservationDate(TOMORROW);
        request.setReservationTime(RESERVATION_TIME);
        request.setNumberOfGuests(VALID_GUESTS);
        request.setCustomerId(TEST_CUSTOMER_ID);
        request.setTableId(TEST_TABLE_ID);
                
        Reservation existingReservation = new Reservation();
        existingReservation.setId(TEST_RESERVATION_ID);
        existingReservation.setReservationDate(TOMORROW);
        existingReservation.setReservationTime(RESERVATION_TIME);
        existingReservation.setStatus(ReservationStatus.CONFIRMED);
                
        when(customerRepository.findById(anyLong())).thenReturn(Optional.of(customer));
        when(tableRepository.findById(anyLong())).thenReturn(Optional.of(table));
        when(reservationRepository.findConflictingReservations(
                anyLong(), any(), any(), any(), anyList()))
                .thenReturn(List.of(existingReservation));
        
        // When & Then
        assertThrows(ConflictException.class, () -> 
            reservationService.createReservation(request));
    }
    
    @Test
    void shouldThrowExceptionWhenExceedsTableCapacity() {
        // Given
        CreateReservationRequest request = new CreateReservationRequest();
        request.setReservationDate(TOMORROW);
        request.setReservationTime(RESERVATION_TIME);
        request.setNumberOfGuests(EXCEEDING_GUESTS);
        request.setCustomerId(TEST_CUSTOMER_ID);
        request.setTableId(TEST_TABLE_ID);
                
        when(customerRepository.findById(anyLong())).thenReturn(Optional.of(customer));
        when(tableRepository.findById(anyLong())).thenReturn(Optional.of(table));
        
        // When & Then
        assertThrows(ValidationException.class, () -> 
            reservationService.createReservation(request));
    }
    
    @Test
    void shouldThrowExceptionWhenReservationTimeBeforeOpening() {
        // Given
        LocalTime earlyTime = OPENING_TIME.minusHours(1);
        CreateReservationRequest request = new CreateReservationRequest();
        request.setReservationDate(TOMORROW);
        request.setReservationTime(earlyTime);
        request.setNumberOfGuests(VALID_GUESTS);
        request.setCustomerId(TEST_CUSTOMER_ID);
        request.setTableId(TEST_TABLE_ID);
                
        when(customerRepository.findById(anyLong())).thenReturn(Optional.of(customer));
        when(tableRepository.findById(anyLong())).thenReturn(Optional.of(table));
        
        // When & Then
        assertThrows(ValidationException.class, () -> 
            reservationService.createReservation(request));
    }
    
    @Test
    void shouldThrowExceptionWhenReservationExtendsPastClosing() {
        // Given
        LocalTime lateTime = CLOSING_TIME.minusHours(1);
        CreateReservationRequest request = new CreateReservationRequest();
        request.setReservationDate(TOMORROW);
        request.setReservationTime(lateTime);
        request.setNumberOfGuests(VALID_GUESTS);
        request.setCustomerId(TEST_CUSTOMER_ID);
        request.setTableId(TEST_TABLE_ID);
                
        when(customerRepository.findById(anyLong())).thenReturn(Optional.of(customer));
        when(tableRepository.findById(anyLong())).thenReturn(Optional.of(table));
        
        // When & Then
        assertThrows(ValidationException.class, () -> 
            reservationService.createReservation(request));
    }
}