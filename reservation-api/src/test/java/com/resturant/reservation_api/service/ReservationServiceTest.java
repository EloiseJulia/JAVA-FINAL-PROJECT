package com.resturant.reservation_api.service;

import com.resturant.reservation_api.dto.request.CreateReservationRequest;
import com.resturant.reservation_api.dto.response.ReservationResponse;
import com.resturant.reservation_api.exception.ResourceNotFoundException;
import com.resturant.reservation_api.exception.TableNotAvailableException;
import com.resturant.reservation_api.model.Customer;
import com.resturant.reservation_api.model.Reservation;
import com.resturant.reservation_api.model.Restaurant;
import com.resturant.reservation_api.model.Table;
import com.resturant.reservation_api.model.enums.ReservationStatus;
import com.resturant.reservation_api.model.enums.TableStatus;
import com.resturant.reservation_api.repository.CustomerRepository;
import com.resturant.reservation_api.repository.ReservationRepository;
import com.resturant.reservation_api.repository.RestaurantRepository;
import com.resturant.reservation_api.repository.TableRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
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
    private TableRepository tableRepository;

    @Mock
    private AvailabilityService availabilityService;

    @InjectMocks
    private ReservationService reservationService;

    private Customer customer;
    private Restaurant restaurant;
    private Table table;
    private Reservation reservation;
    private CreateReservationRequest createRequest;

    @BeforeEach
    void setUp() {
        // Setup customer
        customer = new Customer();
        customer.setId(1L);
        customer.setName("John Doe");
        customer.setEmail("john.doe@example.com");
        customer.setPhone("+1-555-123-4567");

        // Setup restaurant
        restaurant = new Restaurant();
        restaurant.setId(1L);
        restaurant.setName("Test Restaurant");

        // Setup table
        table = new Table();
        table.setId(1L);
        table.setTableNumber(1);
        table.setCapacity(4);
        table.setStatus(TableStatus.AVAILABLE);
        table.setRestaurant(restaurant);

        // Setup reservation
        reservation = new Reservation();
        reservation.setId(1L);
        reservation.setCustomer(customer);
        reservation.setRestaurant(restaurant);
        reservation.setTable(table);
        reservation.setReservationTime(LocalDateTime.now().plusDays(1));
        reservation.setPartySize(2);
        reservation.setStatus(ReservationStatus.PENDING);

        // Setup create request
        createRequest = new CreateReservationRequest();
        createRequest.setCustomerId(1L);
        createRequest.setRestaurantId(1L);
        createRequest.setReservationTime(LocalDateTime.now().plusDays(1));
        createRequest.setPartySize(2);
    }

    @Test
    void createReservation_AutoAssignTable_Success() {
        // Given
        createRequest.setTableId(null); // Auto-assign table
        
        when(customerRepository.findById(anyLong())).thenReturn(Optional.of(customer));
        when(restaurantRepository.findById(anyLong())).thenReturn(Optional.of(restaurant));
        when(availabilityService.findBestAvailableTable(anyLong(), any(LocalDateTime.class), anyInt()))
                .thenReturn(table);
        when(reservationRepository.save(any(Reservation.class))).thenReturn(reservation);
        doNothing().when(availabilityService).validateReservationTime(any(LocalDateTime.class));
        when(availabilityService.isWithinOperatingHours(any(LocalDateTime.class), any(Restaurant.class))).thenReturn(true);

        // When
        ReservationResponse response = reservationService.createReservation(createRequest);

        // Then
        assertNotNull(response);
        assertEquals(reservation.getId(), response.getId());
        assertEquals(reservation.getReservationTime(), response.getReservationTime());
        assertEquals(reservation.getPartySize(), response.getPartySize());

        verify(customerRepository).findById(1L);
        verify(restaurantRepository).findById(1L);
        verify(availabilityService).findBestAvailableTable(1L, createRequest.getReservationTime(), 2);
        verify(reservationRepository).save(any(Reservation.class));
    }

    @Test
    void createReservation_SpecifiedTable_Success() {
        // Given
        createRequest.setTableId(1L);
        
        when(customerRepository.findById(anyLong())).thenReturn(Optional.of(customer));
        when(restaurantRepository.findById(anyLong())).thenReturn(Optional.of(restaurant));
        when(tableRepository.findById(anyLong())).thenReturn(Optional.of(table));
        when(reservationRepository.save(any(Reservation.class))).thenReturn(reservation);
        doNothing().when(availabilityService).validateReservationTime(any(LocalDateTime.class));
        when(availabilityService.isWithinOperatingHours(any(LocalDateTime.class), any(Restaurant.class))).thenReturn(true);
        when(availabilityService.isTableAvailable(anyLong(), any(LocalDateTime.class), anyInt())).thenReturn(true);

        // When
        ReservationResponse response = reservationService.createReservation(createRequest);

        // Then
        assertNotNull(response);
        assertEquals(reservation.getId(), response.getId());
        assertEquals(reservation.getReservationTime(), response.getReservationTime());
        assertEquals(reservation.getPartySize(), response.getPartySize());

        verify(customerRepository).findById(1L);
        verify(restaurantRepository).findById(1L);
        verify(tableRepository).findById(1L);
        verify(reservationRepository).save(any(Reservation.class));
    }

    @Test
    void createReservation_CustomerNotFound_ThrowsResourceNotFoundException() {
        // Given
        when(customerRepository.findById(anyLong())).thenReturn(Optional.empty());

        // When & Then
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
            reservationService.createReservation(createRequest);
        });

        assertTrue(exception.getMessage().contains("Customer"));
        verify(customerRepository).findById(1L);
        verify(reservationRepository, never()).save(any(Reservation.class));
    }

    @Test
    void createReservation_NoAvailableTable_ThrowsTableNotAvailableException() {
        // Given
        createRequest.setTableId(null); // Auto-assign table
        
        when(customerRepository.findById(anyLong())).thenReturn(Optional.of(customer));
        when(restaurantRepository.findById(anyLong())).thenReturn(Optional.of(restaurant));
        when(availabilityService.findBestAvailableTable(anyLong(), any(LocalDateTime.class), anyInt()))
                .thenReturn(null); // No available table
        doNothing().when(availabilityService).validateReservationTime(any(LocalDateTime.class));
        when(availabilityService.isWithinOperatingHours(any(LocalDateTime.class), any(Restaurant.class))).thenReturn(true);

        // When & Then
        TableNotAvailableException exception = assertThrows(TableNotAvailableException.class, () -> {
            reservationService.createReservation(createRequest);
        });

        assertTrue(exception.getMessage().contains("No available table"));
        verify(customerRepository).findById(1L);
        verify(restaurantRepository).findById(1L);
        verify(availabilityService).findBestAvailableTable(1L, createRequest.getReservationTime(), 2);
        verify(reservationRepository, never()).save(any(Reservation.class));
    }

    @Test
    void getReservationById_ReservationExists_ReturnsReservationResponse() {
        // Given
        when(reservationRepository.findById(anyLong())).thenReturn(Optional.of(reservation));

        // When
        ReservationResponse response = reservationService.getReservationById(1L);

        // Then
        assertNotNull(response);
        assertEquals(reservation.getId(), response.getId());
        assertEquals(reservation.getReservationTime(), response.getReservationTime());
        assertEquals(reservation.getPartySize(), response.getPartySize());

        verify(reservationRepository).findById(1L);
    }

    @Test
    void getReservationById_ReservationNotFound_ThrowsResourceNotFoundException() {
        // Given
        when(reservationRepository.findById(anyLong())).thenReturn(Optional.empty());

        // When & Then
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
            reservationService.getReservationById(1L);
        });

        assertTrue(exception.getMessage().contains("Reservation"));
        verify(reservationRepository).findById(1L);
    }

    @Test
    void confirmReservation_PendingReservation_Success() {
        // Given
        reservation.setStatus(ReservationStatus.PENDING);
        
        when(reservationRepository.findById(anyLong())).thenReturn(Optional.of(reservation));
        when(reservationRepository.save(any(Reservation.class))).thenReturn(reservation);

        // When
        ReservationResponse response = reservationService.confirmReservation(1L);

        // Then
        assertNotNull(response);
        assertEquals(ReservationStatus.CONFIRMED, response.getStatus());

        verify(reservationRepository).findById(1L);
        verify(reservationRepository).save(any(Reservation.class));
    }

    @Test
    void getAllReservations_ReturnsListOfReservations() {
        // Given
        List<Reservation> reservations = Arrays.asList(reservation);
        when(reservationRepository.findAll()).thenReturn(reservations);

        // When
        List<ReservationResponse> response = reservationService.getAllReservations();

        // Then
        assertNotNull(response);
        assertEquals(1, response.size());
        assertEquals(reservation.getId(), response.get(0).getId());

        verify(reservationRepository).findAll();
    }
}