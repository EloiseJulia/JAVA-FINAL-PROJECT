package com.restaurant.service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.restaurant.dto.request.CreateReservationRequest;
import com.restaurant.dto.response.AvailableTableResponse;
import com.restaurant.dto.response.ReservationResponse;
import com.restaurant.exception.DoubleBookingException;
import com.restaurant.exception.InvalidCancellationException;
import com.restaurant.exception.InvalidDateException;
import com.restaurant.exception.NoAvailableTableException;
import com.restaurant.model.Customer;
import com.restaurant.model.Reservation;
import com.restaurant.model.ReservationStatus;
import com.restaurant.model.Restaurant;
import com.restaurant.model.RestaurantTable;
import com.restaurant.repository.CustomerRepository;
import com.restaurant.repository.ReservationRepository;
import com.restaurant.repository.RestaurantRepository;
import com.restaurant.repository.RestaurantTableRepository;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock
    private ReservationRepository reservationRepository;
    @Mock
    private CustomerRepository customerRepository;
    @Mock
    private RestaurantRepository restaurantRepository;
    @Mock
    private RestaurantTableRepository restaurantTableRepository;
    @Mock
    private RestaurantService restaurantService;

    @InjectMocks
    private ReservationService reservationService;

    private Customer customer;
    private Restaurant restaurant;
    private RestaurantTable table;
    private Reservation savedReservation;

    @BeforeEach
    void setUp() {
        customer = new Customer("John", "john@test.com", "123");
        restaurant = new Restaurant("Test", "Addr", LocalTime.of(12, 0), LocalTime.of(22, 0));
        table = new RestaurantTable(1, 4, restaurant);
        savedReservation = new Reservation(customer, table, LocalDate.now().plusDays(1), LocalTime.of(18, 0), 2);
        savedReservation.setId(1L);
        savedReservation.setStatus(ReservationStatus.CONFIRMED);
        customer.setId(1L);
        restaurant.setId(1L);
        table.setId(1L);
    }

    @Test
    void shouldCreateReservationSuccessfully() {
        // Given
        CreateReservationRequest request = new CreateReservationRequest();
        request.setCustomerId(1L);
        request.setRestaurantId(1L);
        request.setDate(LocalDate.now().plusDays(1));
        request.setStartTime(LocalTime.of(18, 0));
        request.setGuests(2);
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));
        when(restaurantTableRepository.findByRestaurantId(1L)).thenReturn(Arrays.asList(table));
        when(reservationRepository.findByTableIdAndDate(table.getId(), request.getDate())).thenReturn(Arrays.asList());  // 无冲突
        when(reservationRepository.save(any(Reservation.class))).thenReturn(savedReservation);

        // When
        ReservationResponse response = reservationService.createReservation(request);

        // Then
        assertNotNull(response);
        assertEquals(ReservationStatus.CONFIRMED, response.getStatus());
        verify(reservationRepository, times(1)).save(any(Reservation.class));
    }

    @Test
    void shouldThrowDoubleBookingExceptionWhenTableBooked() {
        // Given
        CreateReservationRequest request = new CreateReservationRequest();
        request.setCustomerId(1L);
        request.setRestaurantId(1L);
        request.setDate(LocalDate.now().plusDays(1));
        request.setStartTime(LocalTime.of(18, 0));
        request.setGuests(2);
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));
        when(restaurantTableRepository.findByRestaurantId(1L)).thenReturn(Arrays.asList(table));  // 容量 OK，分配桌
        Reservation conflicting = new Reservation(customer, table, request.getDate(), LocalTime.of(17, 0), 2);  // 重叠 (17:00-19:00 vs 18:00-20:00)
        conflicting.setStatus(ReservationStatus.CONFIRMED);
        when(reservationRepository.findByTableIdAndDate(table.getId(), request.getDate())).thenReturn(Arrays.asList(conflicting));  // 冲突检查返回重叠

        // When & Then
        DoubleBookingException exception = assertThrows(DoubleBookingException.class, () -> reservationService.createReservation(request));
        assertEquals("Table 1 is already booked at that time", exception.getMessage());
    }

    @Test
    void shouldThrowInvalidDateExceptionForPastDate() {
        // Given
        CreateReservationRequest request = new CreateReservationRequest();
        request.setCustomerId(1L);
        request.setRestaurantId(1L);
        request.setDate(LocalDate.now().minusDays(1));
        request.setStartTime(LocalTime.of(18, 0));
        request.setGuests(2);
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));

        // When & Then
        InvalidDateException exception = assertThrows(InvalidDateException.class, () -> reservationService.createReservation(request));
        assertEquals("Cannot book for past dates", exception.getMessage());
    }

    @Test
    void shouldThrowNoAvailableTableExceptionWhenNoCapacity() {
        // Given
        CreateReservationRequest request = new CreateReservationRequest();
        request.setCustomerId(1L);
        request.setRestaurantId(1L);
        request.setDate(LocalDate.now().plusDays(1));
        request.setStartTime(LocalTime.of(18, 0));
        request.setGuests(10);
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));
        when(restaurantTableRepository.findByRestaurantId(1L)).thenReturn(Arrays.asList(table));  // capacity 4 < 10

        // When & Then
        NoAvailableTableException exception = assertThrows(NoAvailableTableException.class, () -> reservationService.createReservation(request));
        assertTrue(exception.getMessage().contains("No table available for 10 guests"));
    }

    @Test
    void shouldGetAvailabilitySuccessfully() {
        // Given
        when(restaurantRepository.existsById(1L)).thenReturn(true);
        when(restaurantTableRepository.findByRestaurantId(1L)).thenReturn(Arrays.asList(table));
        when(reservationRepository.findByTableIdAndDate(table.getId(), LocalDate.now().plusDays(1))).thenReturn(Arrays.asList());  // 无活跃

        // When
        List<AvailableTableResponse> available = reservationService.getAvailability(1L, LocalDate.now().plusDays(1));

        // Then
        assertFalse(available.isEmpty());
        assertEquals(1, available.size());
    }

    @Test
    void shouldCancelReservationSuccessfully() {
        // Given
        Reservation reservation = new Reservation(customer, table, LocalDate.now().plusDays(1), LocalTime.of(18, 0), 2);
        reservation.setId(1L);
        reservation.setStatus(ReservationStatus.CONFIRMED);
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));
        when(reservationRepository.save(any(Reservation.class))).thenReturn(reservation);

        // When
        reservationService.cancelReservation(1L);

        // Then
        assertEquals(ReservationStatus.CANCELLED, reservation.getStatus());
        verify(reservationRepository, times(1)).save(reservation);
    }

    @Test
    void shouldThrowInvalidCancellationExceptionForCancelledReservation() {
        // Given
        Reservation reservation = new Reservation(customer, table, LocalDate.now().plusDays(1), LocalTime.of(18, 0), 2);
        reservation.setId(1L);
        reservation.setStatus(ReservationStatus.CANCELLED);
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));

        // When & Then
        InvalidCancellationException exception = assertThrows(InvalidCancellationException.class, () -> reservationService.cancelReservation(1L));
        assertEquals("Cannot cancel a CANCELLED reservation", exception.getMessage());
    }
}