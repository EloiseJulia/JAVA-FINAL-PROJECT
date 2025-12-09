package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.CreateReservationRequest;
import com.restaurant.reservation_api.exception.ConflictException;
import com.restaurant.reservation_api.exception.ValidationException;
import com.restaurant.reservation_api.model.Customer;
import com.restaurant.reservation_api.model.Reservation;
import com.restaurant.reservation_api.model.ReservationStatus;
import com.restaurant.reservation_api.model.Restaurant;
import com.restaurant.reservation_api.model.RestaurantTable;
import com.restaurant.reservation_api.model.RoleName;
import com.restaurant.reservation_api.repository.CustomerRepository;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.repository.RestaurantTableRepository;
import com.restaurant.reservation_api.security.SecurityUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private RestaurantTableRepository tableRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private SecurityUtils securityUtils;

    @InjectMocks
    private ReservationService reservationService;

    private RestaurantTable table;
    private Customer customer;

    @BeforeEach
    void setUp() {
        lenient().when(securityUtils.hasRole(RoleName.ADMIN)).thenReturn(true);

        customer = new Customer();
        customer.setId(1L);
        customer.setFirstName("Test");
        customer.setLastName("User");
        customer.setEmail("test@example.com");
        customer.setPhoneNumber("1234567890");

        Restaurant restaurant = new Restaurant();
        restaurant.setId(10L);
        restaurant.setName("Java Bistro");
        restaurant.setAddress("123 Code Street");
        restaurant.setPhoneNumber("+1234567890");
        restaurant.setOpenTime(LocalTime.of(10, 0));
        restaurant.setCloseTime(LocalTime.of(22, 0));

        table = new RestaurantTable();
        table.setId(5L);
        table.setTableNumber(1);
        table.setCapacity(4);
        table.setRestaurant(restaurant);
    }

    @Test
    void createReservation_success_shouldReturnPendingStatus() {
        CreateReservationRequest request = buildRequest(2, LocalTime.of(12, 0));

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(tableRepository.findById(5L)).thenReturn(Optional.of(table));
        when(reservationRepository.findByTableIdAndDateAndStatusIn(Mockito.eq(5L), any(), any()))
                .thenReturn(List.of());
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(invocation -> {
            Reservation reservation = invocation.getArgument(0);
            reservation.setId(99L);
            return reservation;
        });

        var response = reservationService.createReservation(request);

        assertEquals(ReservationStatus.PENDING, response.getStatus());
        assertEquals(99L, response.getId());
        assertEquals(table.getRestaurant().getId(), response.getRestaurantId());
    }

    @Test
    void createReservation_whenDoubleBooked_shouldThrowConflict() {
        CreateReservationRequest request = buildRequest(2, LocalTime.of(12, 0));
        Reservation existing = new Reservation();
        existing.setTime(LocalTime.of(12, 0));
        existing.setStatus(ReservationStatus.CONFIRMED);

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(tableRepository.findById(5L)).thenReturn(Optional.of(table));
        when(reservationRepository.findByTableIdAndDateAndStatusIn(Mockito.eq(5L), any(), any()))
                .thenReturn(List.of(existing));

        assertThrows(ConflictException.class, () -> reservationService.createReservation(request));
    }

    @Test
    void createReservation_whenCapacityExceeded_shouldThrowValidation() {
        CreateReservationRequest request = buildRequest(6, LocalTime.of(12, 0));

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(tableRepository.findById(5L)).thenReturn(Optional.of(table));

        assertThrows(ValidationException.class, () -> reservationService.createReservation(request));
    }

    @Test
    void createReservation_outsideOpeningHours_shouldThrowValidation() {
        // 08:00 早于开门时间 10:00
        CreateReservationRequest request = buildRequest(2, LocalTime.of(8, 0));

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(tableRepository.findById(5L)).thenReturn(Optional.of(table));

        assertThrows(ValidationException.class, () -> reservationService.createReservation(request));
    }

    @Test
    void cancelReservation_whenStatusCompleted_shouldThrowConflict() {
        Reservation reservation = new Reservation();
        reservation.setStatus(ReservationStatus.COMPLETED);
        reservation.setCustomer(customer);
        reservation.setTable(table);

        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));

        assertThrows(ConflictException.class, () -> reservationService.cancelReservation(1L));
    }

    @Test
    void confirmReservation_shouldMoveToConfirmed() {
        Reservation reservation = new Reservation();
        reservation.setStatus(ReservationStatus.PENDING);
        reservation.setCustomer(customer);
        reservation.setTable(table);
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = reservationService.confirmReservation(1L);

        assertEquals(ReservationStatus.CONFIRMED, response.getStatus());
    }

    @Test
    void completeReservation_shouldMoveToCompleted() {
        Reservation reservation = new Reservation();
        reservation.setStatus(ReservationStatus.CONFIRMED);
        reservation.setCustomer(customer);
        reservation.setTable(table);
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = reservationService.completeReservation(1L);

        assertEquals(ReservationStatus.COMPLETED, response.getStatus());
    }

    @Test
    void markNoShow_shouldMoveToNoShow() {
        Reservation reservation = new Reservation();
        reservation.setStatus(ReservationStatus.CONFIRMED);
        reservation.setCustomer(customer);
        reservation.setTable(table);
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = reservationService.markNoShow(1L);

        assertEquals(ReservationStatus.NO_SHOW, response.getStatus());
    }

    private CreateReservationRequest buildRequest(int numGuests, LocalTime time) {
        CreateReservationRequest request = new CreateReservationRequest();
        request.setCustomerId(1L);
        request.setTableId(5L);
        request.setDate(LocalDate.now().plusDays(1));
        request.setTime(time);
        request.setNumGuests(numGuests);
        return request;
    }
}
