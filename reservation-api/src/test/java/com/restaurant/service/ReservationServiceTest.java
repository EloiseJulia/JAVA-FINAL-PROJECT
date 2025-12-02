package com.restaurant.service;

import com.restaurant.dto.ReservationRequest;
import com.restaurant.dto.ReservationResponse;
import com.restaurant.entity.Customer;
import com.restaurant.entity.Reservation;
import com.restaurant.entity.ReservationStatus;
import com.restaurant.entity.Restaurant;
import com.restaurant.entity.RestaurantTable;
import com.restaurant.exception.ConflictException;
import com.restaurant.repository.CustomerRepository;
import com.restaurant.repository.ReservationRepository;
import com.restaurant.repository.RestaurantRepository;
import com.restaurant.repository.RestaurantTableRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock
    private ReservationRepository reservationRepository;
    @Mock
    private RestaurantRepository restaurantRepository;
    @Mock
    private CustomerRepository customerRepository;
    @Mock
    private RestaurantTableRepository tableRepository;

    @InjectMocks
    private ReservationService reservationService;

    private Restaurant restaurant;
    private Customer customer;
    private RestaurantTable table;

    @BeforeEach
    void setUp() {
        restaurant = new Restaurant();
        ReflectionTestUtils.setField(restaurant, "id", 1L);
        restaurant.setName("Test Restaurant");
        restaurant.setOpenTime(LocalTime.of(10, 0));
        restaurant.setCloseTime(LocalTime.of(22, 0));

        table = new RestaurantTable();
        ReflectionTestUtils.setField(table, "id", 1L);
        table.setTableNumber(1);
        table.setCapacity(4);
        table.setRestaurant(restaurant);

        customer = new Customer();
        ReflectionTestUtils.setField(customer, "id", 1L);
        customer.setFirstName("John");
    }

    @Test
    void createReservation_Success() {
        ReservationRequest request = new ReservationRequest(
                1L, 1L, LocalDate.now().plusDays(1), LocalTime.of(12, 0), 2
        );

        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(tableRepository.findByRestaurantId(1L)).thenReturn(List.of(table));
        when(reservationRepository.findByTableIdAndReservationDate(any(), any()))
                .thenReturn(Collections.emptyList());
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(invocation -> {
            Reservation res = invocation.getArgument(0);
            ReflectionTestUtils.setField(res, "id", 100L);
            return res;
        });

        ReservationResponse response = reservationService.createReservation(request);

        assertNotNull(response);
        assertEquals("CONFIRMED", response.status());
        assertEquals(100L, response.id());
        verify(reservationRepository).save(any(Reservation.class));
    }

    @Test
    void createReservation_Conflict_DoubleBooking() {
        ReservationRequest request = new ReservationRequest(
                1L, 1L, LocalDate.now().plusDays(1), LocalTime.of(12, 0), 2
        );

        Reservation existing = new Reservation();
        existing.setReservationTime(LocalTime.of(12, 0));
        existing.setStatus(ReservationStatus.CONFIRMED);

        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(tableRepository.findByRestaurantId(1L)).thenReturn(List.of(table));
        when(reservationRepository.findByTableIdAndReservationDate(any(), any()))
                .thenReturn(List.of(existing));

        assertThrows(ConflictException.class, () -> reservationService.createReservation(request));
    }

    @Test
    void createReservation_OutsideHours() {
        ReservationRequest request = new ReservationRequest(
                1L, 1L, LocalDate.now().plusDays(1), LocalTime.of(23, 0), 2
        );

        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));

        assertThrows(ConflictException.class, () -> reservationService.createReservation(request));
    }

    @Test
    void createReservation_CapacityExceeded() {
        ReservationRequest request = new ReservationRequest(
                1L, 1L, LocalDate.now().plusDays(1), LocalTime.of(18, 0), 10
        );

        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(tableRepository.findByRestaurantId(1L)).thenReturn(List.of(table));

        assertThrows(ConflictException.class, () -> reservationService.createReservation(request));
    }

    @Test
    void cancelReservation_Success() {
        Reservation reservation = new Reservation();
        reservation.setStatus(ReservationStatus.PENDING);

        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));

        reservationService.cancelReservation(1L);

        assertEquals(ReservationStatus.CANCELLED, reservation.getStatus());
        verify(reservationRepository).save(reservation);
    }
}
