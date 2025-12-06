package com.restaurant.service;

import com.restaurant.dto.request.CreateReservationRequest;
import com.restaurant.exception.BusinessException;
import com.restaurant.exception.ConflictException;
import com.restaurant.exception.ResourceNotFoundException;
import com.restaurant.model.*;
import com.restaurant.repository.*;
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
public class ReservationServiceTest {

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private RestaurantRepository restaurantRepository;

    @Mock
    private RestaurantTableRepository tableRepository;

    @InjectMocks
    private ReservationService service;

    private Restaurant restaurant;
    private RestaurantTable table;
    private Customer customer;
    private CreateReservationRequest validRequest;

    @BeforeEach
    void setup() {
        restaurant = new Restaurant();
        restaurant.setId(1L);
        restaurant.setName("Test Restaurant");
        restaurant.setOpenTime(LocalTime.of(11, 0));
        restaurant.setCloseTime(LocalTime.of(23, 0));

        table = new RestaurantTable();
        table.setId(1L);
        table.setTableNumber(1);
        table.setCapacity(2);
        table.setRestaurant(restaurant);

        customer = new Customer();
        customer.setId(1L);
        customer.setFullName("Alice Johnson");
        customer.setEmail("alice@example.com");

        validRequest = new CreateReservationRequest();
        validRequest.restaurantId = 1L;
        validRequest.tableId = 1L;
        validRequest.customerId = 1L;
        validRequest.date = LocalDate.now().plusDays(1);
        validRequest.time = LocalTime.of(18, 0);
        validRequest.numGuests = 2;
        validRequest.durationMinutes = 120;
    }

    @Test
    @SuppressWarnings("null")
    void testCreateReservationSuccess() {
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));
        when(tableRepository.findById(1L)).thenReturn(Optional.of(table));
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(reservationRepository.findByTableAndDateAndStatusIn(eq(table), any(), anyList())).thenReturn(List.of());
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(invocation -> {
            Reservation r = invocation.getArgument(0);
            r.setId(1L);
            return r;
        });

        Reservation result = service.create(validRequest);

        assertNotNull(result);
        assertEquals(2, result.getNumGuests());
        assertEquals(ReservationStatus.CONFIRMED, result.getStatus());
        verify(reservationRepository, times(1)).save(any(Reservation.class));
    }

    @Test
    @SuppressWarnings("null")
    void testCreateReservationWhenCapacityExceeded() {
        validRequest.numGuests = 999;

        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));
        when(tableRepository.findById(1L)).thenReturn(Optional.of(table));
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));

        ConflictException exception = assertThrows(ConflictException.class, () -> service.create(validRequest));
        assertEquals("Number of guests exceeds table capacity", exception.getMessage());
    }

    @Test
    @SuppressWarnings("null")
    void testCreateReservationWhenTimeOverlaps() {
        Reservation existingReservation = new Reservation();
        existingReservation.setId(1L);
        existingReservation.setDate(validRequest.date);
        existingReservation.setTime(LocalTime.of(18, 0));
        existingReservation.setDurationMinutes(120);
        existingReservation.setStatus(ReservationStatus.CONFIRMED);

        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));
        when(tableRepository.findById(1L)).thenReturn(Optional.of(table));
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(reservationRepository.findByTableAndDateAndStatusIn(eq(table), any(), anyList()))
                .thenReturn(List.of(existingReservation));

        ConflictException exception = assertThrows(ConflictException.class, () -> service.create(validRequest));
        assertEquals("Table already booked (time slot overlaps)", exception.getMessage());
    }

    @Test
    @SuppressWarnings("null")
    void testCreateReservationInThePast() {
        validRequest.date = LocalDate.now().minusDays(1);

        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));
        when(tableRepository.findById(1L)).thenReturn(Optional.of(table));
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));

        ConflictException exception = assertThrows(ConflictException.class, () -> service.create(validRequest));
        assertEquals("Cannot book in the past", exception.getMessage());
    }

    @Test
    @SuppressWarnings("null")
    void testCreateReservationOutsideOpeningHoursBefore() {
        validRequest.time = LocalTime.of(9, 0); // Before 11:00 opening

        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));
        when(tableRepository.findById(1L)).thenReturn(Optional.of(table));
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));

        ConflictException exception = assertThrows(ConflictException.class, () -> service.create(validRequest));
        assertEquals("Booking outside opening hours", exception.getMessage());
    }

    @Test
    @SuppressWarnings("null")
    void testCreateReservationOutsideOpeningHoursAfter() {
        validRequest.time = LocalTime.of(23, 0);
        validRequest.durationMinutes = 120; // Ends at 01:00 (after 23:00 close)

        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));
        when(tableRepository.findById(1L)).thenReturn(Optional.of(table));
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));

        ConflictException exception = assertThrows(ConflictException.class, () -> service.create(validRequest));
        assertEquals("Booking outside opening hours", exception.getMessage());
    }

    @Test
    @SuppressWarnings("null")
    void testCreateReservationWhenRestaurantNotFound() {
        when(restaurantRepository.findById(1L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> service.create(validRequest));
        assertEquals("Restaurant not found", exception.getMessage());
    }

    @Test
    @SuppressWarnings("null")
    void testCreateReservationWithNullCustomerId() {
        validRequest.customerId = null;

        BusinessException exception = assertThrows(BusinessException.class, () -> service.create(validRequest));
        assertTrue(exception.getMessage().contains("customerId is required"));
    }

    @Test
    @SuppressWarnings("null")
    void testFindByIdNotFound() {
        when(reservationRepository.findById(9999L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> service.findById(9999L));
        assertEquals("Reservation not found", exception.getMessage());
    }

    @Test
    @SuppressWarnings("null")
    void testCancelReservationSuccess() {
        Reservation reservation = new Reservation();
        reservation.setId(1L);
        reservation.setStatus(ReservationStatus.CONFIRMED);

        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));

        assertDoesNotThrow(() -> service.cancel(1L));
        assertEquals(ReservationStatus.CANCELLED, reservation.getStatus());
        verify(reservationRepository, times(1)).save(reservation);
    }
}