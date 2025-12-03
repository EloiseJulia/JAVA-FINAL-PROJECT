package com.restaurant.reservation.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.restaurant.reservation.dto.request.CreateReservationRequest;
import com.restaurant.reservation.dto.response.ReservationResponse;
import com.restaurant.reservation.model.Customer;
import com.restaurant.reservation.model.Reservation;
import com.restaurant.reservation.model.ReservationStatus;
import com.restaurant.reservation.model.Restaurant;
import com.restaurant.reservation.model.RestaurantTable;
import com.restaurant.reservation.repository.CustomerRepository;
import com.restaurant.reservation.repository.ReservationRepository;
import com.restaurant.reservation.repository.RestaurantTableRepository;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock
    private ReservationRepository reservationRepository;
    @Mock
    private CustomerRepository customerRepository;
    @Mock
    private RestaurantTableRepository restaurantTableRepository;

    @InjectMocks
    private ReservationService reservationService;

    @Test
    void createReservationFailsWhenCapacityExceeded() {
        CreateReservationRequest request = baseRequest();
        request.setPartySize(5);
        RestaurantTable table = buildTable(2, 4);
        when(customerRepository.findById(1L)).thenReturn(Optional.of(buildCustomer(1L)));
        when(restaurantTableRepository.findById(2L)).thenReturn(Optional.of(table));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
            () -> reservationService.createReservation(request));

        assertThat(ex.getStatusCode().value()).isEqualTo(HttpStatus.BAD_REQUEST.value());
    }

    @Test
    void createReservationFailsForPastDate() {
        CreateReservationRequest request = baseRequest();
        request.setReservationDate(LocalDate.now().minusDays(1));
        when(customerRepository.findById(1L)).thenReturn(Optional.of(buildCustomer(1L)));
        when(restaurantTableRepository.findById(2L)).thenReturn(Optional.of(buildTable(2, 4)));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
            () -> reservationService.createReservation(request));

        assertThat(ex.getStatusCode().value()).isEqualTo(HttpStatus.BAD_REQUEST.value());
    }

    @Test
    void createReservationFailsOnOverlap() {
        CreateReservationRequest request = baseRequest();
        LocalDate date = request.getReservationDate();
        RestaurantTable table = buildTable(2, 4);
        Reservation existing = new Reservation();
        existing.setStartTime(LocalTime.of(13, 0));
        existing.setStatus(ReservationStatus.CONFIRMED);

        when(customerRepository.findById(1L)).thenReturn(Optional.of(buildCustomer(1L)));
        when(restaurantTableRepository.findById(2L)).thenReturn(Optional.of(table));
        when(reservationRepository.findByRestaurantTableIdAndReservationDateAndStatusIn(
            anyLong(), any(LocalDate.class), any()))
            .thenReturn(List.of(existing));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
            () -> reservationService.createReservation(request));

        assertThat(ex.getStatusCode().value()).isEqualTo(HttpStatus.CONFLICT.value());
    }

    @Test
    void cancelReservationSetsStatusCancelled() {
        Reservation reservation = new Reservation();
        reservation.setStatus(ReservationStatus.PENDING);
        when(reservationRepository.findById(10L)).thenReturn(Optional.of(reservation));
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ReservationResponse response = reservationService.cancelReservation(10L);

        assertThat(response.getStatus()).isEqualTo(ReservationStatus.CANCELLED.name());
        verify(reservationRepository, times(1)).save(any(Reservation.class));
    }

    @Test
    void cancelReservationRejectsWhenAlreadyCancelledOrCompleted() {
        Reservation reservation = new Reservation();
        reservation.setStatus(ReservationStatus.CANCELLED);
        when(reservationRepository.findById(13L)).thenReturn(Optional.of(reservation));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
            () -> reservationService.cancelReservation(13L));

        assertThat(ex.getStatusCode().value()).isEqualTo(HttpStatus.CONFLICT.value());
    }

    @Test
    void completeReservationOnlyWhenConfirmed() {
        Reservation reservation = new Reservation();
        reservation.setStatus(ReservationStatus.CONFIRMED);
        when(reservationRepository.findById(11L)).thenReturn(Optional.of(reservation));
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ReservationResponse response = reservationService.completeReservation(11L);

        assertThat(response.getStatus()).isEqualTo(ReservationStatus.COMPLETED.name());
    }

    @Test
    void completeReservationRejectsWrongStatus() {
        Reservation reservation = new Reservation();
        reservation.setStatus(ReservationStatus.PENDING);
        when(reservationRepository.findById(12L)).thenReturn(Optional.of(reservation));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
            () -> reservationService.completeReservation(12L));

        assertThat(ex.getStatusCode().value()).isEqualTo(HttpStatus.CONFLICT.value());
    }

    @Test
    void createReservationFailsOutsideBusinessHours() {
        CreateReservationRequest request = baseRequest();
        request.setStartTime(LocalTime.of(9, 0)); // before open 10:00
        RestaurantTable table = buildTable(2, 4);
        when(customerRepository.findById(1L)).thenReturn(Optional.of(buildCustomer(1L)));
        when(restaurantTableRepository.findById(2L)).thenReturn(Optional.of(table));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
            () -> reservationService.createReservation(request));

        assertThat(ex.getStatusCode().value()).isEqualTo(HttpStatus.BAD_REQUEST.value());
    }

    private CreateReservationRequest baseRequest() {
        CreateReservationRequest request = new CreateReservationRequest();
        request.setCustomerId(1L);
        request.setRestaurantTableId(2L);
        request.setReservationDate(LocalDate.now().plusDays(1));
        request.setStartTime(LocalTime.of(14, 0));
        request.setPartySize(2);
        return request;
    }

    private Customer buildCustomer(Long id) {
        Customer customer = new Customer();
        customer.setName("Alice");
        customer.setEmail("alice@example.com");
        ReflectionTestUtils.setField(customer, "id", id);
        return customer;
    }

    private RestaurantTable buildTable(long id, int capacity) {
        RestaurantTable table = new RestaurantTable();
        table.setTableNumber("T" + id);
        table.setCapacity(capacity);
        Restaurant restaurant = new Restaurant();
        restaurant.setOpenTime(LocalTime.of(10, 0));
        restaurant.setCloseTime(LocalTime.of(22, 0));
        table.setRestaurant(restaurant);
        ReflectionTestUtils.setField(table, "id", id);
        return table;
    }
}
