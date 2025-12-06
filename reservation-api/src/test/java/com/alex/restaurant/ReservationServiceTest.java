package com.alex.restaurant;

import com.alex.restaurant.dto.request.ReservationCreateRequest;
import com.alex.restaurant.entity.*;
import com.alex.restaurant.exception.DoubleBookingException;
import com.alex.restaurant.exception.InvalidReservationException;
import com.alex.restaurant.exception.ResourceNotFoundException;
import com.alex.restaurant.repository.CustomerRepository;
import com.alex.restaurant.repository.ReservationRepository;
import com.alex.restaurant.repository.TableRepository;
import com.alex.restaurant.service.ReservationService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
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
    private CustomerRepository customerRepository;

    @InjectMocks
    private ReservationService reservationService;

    private Customer customer;
    private Table table;
    private Restaurant restaurant;
    private ReservationCreateRequest validRequest;

    @BeforeEach
    void setUp() {
        // 客户
        customer = new Customer();
        customer.setId(1L);
        customer.setFirstName("John");
        customer.setLastName("Doe");

        // 餐厅
        restaurant = new Restaurant();
        restaurant.setOpeningStart(LocalTime.of(12, 0));
        restaurant.setOpeningEnd(LocalTime.of(22, 0));

        // 餐桌
        table = new Table();
        table.setId(1L);
        table.setTableNumber("T1");
        table.setCapacity(4);
        table.setRestaurant(restaurant);

        // 有效请求
        validRequest = ReservationCreateRequest.builder()
                .customerId(1L)
                .tableId(1L)
                .date(LocalDate.now().plusDays(1))
                .startTime(LocalTime.of(18, 0))
                .guests(2)
                .build();
    }

    @Test
    void shouldCreateReservationSuccessfully() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(tableRepository.findById(1L)).thenReturn(Optional.of(table));
        when(reservationRepository.findAllByTableIdAndDate(1L, validRequest.getDate())).thenReturn(new ArrayList<>());
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(invocation -> {
            Reservation res = invocation.getArgument(0);
            res.setId(999L); // 随便给个 id 就行！
            return res;
        });

        var response = reservationService.createReservation(validRequest);

        assertNotNull(response.getId());
        assertEquals(ReservationStatus.PENDING, response.getStatus());
        verify(reservationRepository).save(any(Reservation.class));
    }

    @Test
    void shouldThrowWhenGuestsExceedCapacity() {
        validRequest.setGuests(10); // 超过容量4

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(tableRepository.findById(1L)).thenReturn(Optional.of(table));

        var exception = assertThrows(InvalidReservationException.class,
                () -> reservationService.createReservation(validRequest));
        assertTrue(exception.getMessage().contains("exceed table capacity"));
    }

    @Test
    void shouldThrowWhenBookingInPast() {
        validRequest.setDate(LocalDate.now().minusDays(1));

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(tableRepository.findById(1L)).thenReturn(Optional.of(table));

        var exception = assertThrows(InvalidReservationException.class,
                () -> reservationService.createReservation(validRequest));
        assertTrue(exception.getMessage().contains("past"));
    }

    @Test
    void shouldThrowWhenOutsideOpeningHours() {
        validRequest.setStartTime(LocalTime.of(23, 0)); // 23点在22点之后

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(tableRepository.findById(1L)).thenReturn(Optional.of(table));
        when(reservationRepository.findAllByTableIdAndDate(1L, validRequest.getDate())).thenReturn(new ArrayList<>());

        var exception = assertThrows(InvalidReservationException.class,
                () -> reservationService.createReservation(validRequest));
        assertTrue(exception.getMessage().contains("Outside hours"));
    }

    @Test
    void shouldThrowWhenDoubleBooking() {
        Reservation existing = new Reservation();
        existing.setStatus(ReservationStatus.PENDING);
        existing.setStartTime(LocalTime.of(17, 30));
        existing.setDurationMinutes(120);

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(tableRepository.findById(1L)).thenReturn(Optional.of(table));
        when(reservationRepository.findAllByTableIdAndDate(1L, validRequest.getDate()))
                .thenReturn(List.of(existing));

        var exception = assertThrows(DoubleBookingException.class,
                () -> reservationService.createReservation(validRequest));
        assertTrue(exception.getMessage().contains("overlaps"));
    }

    @Test
    void shouldCancelPendingReservation() {
        Reservation res = new Reservation();
        res.setId(1L);
        res.setStatus(ReservationStatus.PENDING);

        when(reservationRepository.findById(1L)).thenReturn(Optional.of(res));

        reservationService.cancelReservation(1L);

        assertEquals(ReservationStatus.CANCELLED, res.getStatus());
        verify(reservationRepository).save(res);
    }

    @Test
    void shouldThrowWhenCancelNonPendingOrConfirmed() {
        Reservation res = new Reservation();
        res.setId(1L);
        res.setStatus(ReservationStatus.COMPLETED);

        when(reservationRepository.findById(1L)).thenReturn(Optional.of(res));

        var exception = assertThrows(InvalidReservationException.class,
                () -> reservationService.cancelReservation(1L));
        assertTrue(exception.getMessage().contains("PENDING or CONFIRMED"));
    }
}