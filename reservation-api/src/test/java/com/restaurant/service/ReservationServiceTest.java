package com.restaurant.service;

import com.restaurant.entity.Customer;
import com.restaurant.entity.DiningTable;
import com.restaurant.entity.Reservation;
import com.restaurant.entity.Restaurant;
import com.restaurant.enums.ReservationStatus;
import com.restaurant.exception.ConflictException;
import com.restaurant.exception.ValidationException;
import com.restaurant.repository.CustomerRepository;
import com.restaurant.repository.DiningTableRepository;
import com.restaurant.repository.ReservationRepository;
import com.restaurant.repository.RestaurantRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock
    private ReservationRepository reservationRepository;
    @Mock
    private RestaurantRepository restaurantRepository;
    @Mock
    private DiningTableRepository diningTableRepository;
    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private ReservationService reservationService;

    private Restaurant restaurant;
    private DiningTable table;
    private Customer customer;
    private final LocalDate date = LocalDate.of(2026, 1, 1);
    private final LocalTime startTime = LocalTime.of(18, 0);

    @BeforeEach
    void setUp() {
        restaurant = new Restaurant();
        restaurant.setOpeningTime(LocalTime.of(10, 0));
        restaurant.setClosingTime(LocalTime.of(22, 0));
        ReflectionTestUtils.setField(restaurant, "id", 1L);

        table = new DiningTable();
        table.setCapacity(4);
        table.setRestaurant(restaurant);

        customer = new Customer();
    }

    @Test
    void shouldCreateReservationWithPendingStatus() {
        mockLookups();
        when(reservationRepository.findByTableAndReservationDate(table, date))
                .thenReturn(List.of());
        when(reservationRepository.save(any(Reservation.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Reservation reservation = reservationService.createReservation(
                1L,
                2L,
                3L,
                date,
                startTime,
                2
        );

        assertEquals(ReservationStatus.PENDING, reservation.getStatus());
        assertEquals(2, reservation.getGuestCount());
    }

    @Test
    void shouldRejectWhenCapacityExceeded() {
        mockLookups();

        assertThrows(
                ValidationException.class,
                () -> reservationService.createReservation(
                        1L,
                        2L,
                        3L,
                        date,
                        startTime,
                        10
                )
        );
    }

    @Test
    void shouldRejectWhenTimeSlotAlreadyBooked() {
        mockLookups();
        Reservation existing = new Reservation();
        existing.setStartTime(startTime);
        existing.setDurationMinutes(120);
        when(reservationRepository.findByTableAndReservationDate(table, date))
                .thenReturn(List.of(existing));

        assertThrows(
                ConflictException.class,
                () -> reservationService.createReservation(
                        1L,
                        2L,
                        3L,
                        date,
                        startTime,
                        2
                )
        );
    }

    @Test
    void shouldRejectCancellingCompletedReservation() {
        Reservation reservation = new Reservation();
        reservation.setStatus(ReservationStatus.COMPLETED);
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));

        assertThrows(ConflictException.class, () -> reservationService.cancel(1L));
    }

    @Test
    void shouldConfirmPendingReservation() {
        Reservation reservation = new Reservation();
        reservation.setStatus(ReservationStatus.PENDING);
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));
        when(reservationRepository.save(any(Reservation.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Reservation confirmed = reservationService.confirm(1L);

        assertEquals(ReservationStatus.CONFIRMED, confirmed.getStatus());
    }

    @Test
    void shouldCompleteOnlyConfirmedReservation() {
        Reservation reservation = new Reservation();
        reservation.setStatus(ReservationStatus.CONFIRMED);
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));
        when(reservationRepository.save(any(Reservation.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Reservation completed = reservationService.complete(1L);

        assertEquals(ReservationStatus.COMPLETED, completed.getStatus());
    }

    private void mockLookups() {
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));
        when(diningTableRepository.findById(2L)).thenReturn(Optional.of(table));
        when(customerRepository.findById(3L)).thenReturn(Optional.of(customer));
    }
}


