package com.restaurant.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import com.restaurant.dto.request.CreateReservationRequest;
import com.restaurant.exception.BadRequestException;
import com.restaurant.exception.ConflictException;
import com.restaurant.model.Customer;
import com.restaurant.model.Reservation;
import com.restaurant.model.ReservationStatus;
import com.restaurant.model.Restaurant;
import com.restaurant.model.TableEntity;
import com.restaurant.repository.ReservationRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock
    private ReservationRepository reservationRepository;
    @Mock
    private TableService tableService;
    @Mock
    private CustomerService customerService;

    @InjectMocks
    private ReservationService reservationService;

    private TableEntity table;
    private Customer customer;
    private Restaurant restaurant;

    @BeforeEach
    void setUp() {
        restaurant = new Restaurant("R", "addr", "phone", LocalTime.of(10, 0), LocalTime.of(22, 0));
        table = new TableEntity("T1", 4, restaurant);
        customer = new Customer("Alice", "a@example.com", "123");
    }

    @Test
    void createReservation_shouldRejectPastStart() {
        LocalDateTime start = LocalDateTime.now().minusHours(1);
        LocalDateTime end = start.plusHours(1);
        CreateReservationRequest request = new CreateReservationRequest(1L, 1L, start, end, 2);
        when(tableService.getTable(1L)).thenReturn(table);
        when(customerService.getCustomerEntity(1L)).thenReturn(customer);

        assertThatThrownBy(() -> reservationService.createReservation(request))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("future");
    }

    @Test
    void createReservation_shouldRejectCapacityOverflow() {
        LocalDateTime start = LocalDateTime.now().plusDays(1).withHour(12).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime end = start.plusHours(1);
        CreateReservationRequest request = new CreateReservationRequest(1L, 1L, start, end, 10);
        when(tableService.getTable(1L)).thenReturn(table);
        when(customerService.getCustomerEntity(1L)).thenReturn(customer);

        assertThatThrownBy(() -> reservationService.createReservation(request))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("capacity");
    }

    @Test
    void createReservation_shouldRejectDifferentDays() {
        LocalDateTime start = LocalDate.now().plusDays(1).atTime(23, 30);
        LocalDateTime end = start.plusHours(2);
        CreateReservationRequest request = new CreateReservationRequest(1L, 1L, start, end, 2);
        when(tableService.getTable(1L)).thenReturn(table);
        when(customerService.getCustomerEntity(1L)).thenReturn(customer);

        assertThatThrownBy(() -> reservationService.createReservation(request))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("same day");
    }

    @Test
    void createReservation_shouldRejectOutsideOpeningHours() {
        LocalDateTime start = LocalDate.now().plusDays(1).atTime(8, 0);
        LocalDateTime end = start.plusHours(1);
        CreateReservationRequest request = new CreateReservationRequest(1L, 1L, start, end, 2);
        when(tableService.getTable(1L)).thenReturn(table);
        when(customerService.getCustomerEntity(1L)).thenReturn(customer);

        assertThatThrownBy(() -> reservationService.createReservation(request))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("opening hours");
    }

    @Test
    void createReservation_shouldRejectConflicts() {
        LocalDateTime start = LocalDateTime.now().plusDays(1).withHour(12).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime end = start.plusHours(1);
        CreateReservationRequest request = new CreateReservationRequest(1L, 1L, start, end, 2);
        when(tableService.getTable(1L)).thenReturn(table);
        when(customerService.getCustomerEntity(1L)).thenReturn(customer);
        when(reservationRepository.findConflicts(eq(table), eq(start), eq(end)))
                .thenReturn(List.of(new Reservation()));

        assertThatThrownBy(() -> reservationService.createReservation(request))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("already reserved");
    }

    @Test
    void confirmReservation_shouldUpdateStatus() {
        Reservation reservation = sampleReservation(ReservationStatus.PENDING);
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));

        var response = reservationService.confirmReservation(1L);

        assertThat(response.status()).isEqualTo(ReservationStatus.CONFIRMED);
    }

    @Test
    void confirmReservation_requiresPending() {
        Reservation reservation = sampleReservation(ReservationStatus.CONFIRMED);
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));

        assertThatThrownBy(() -> reservationService.confirmReservation(1L))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void completeReservation_requiresConfirmed() {
        Reservation reservation = sampleReservation(ReservationStatus.PENDING);
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));

        assertThatThrownBy(() -> reservationService.completeReservation(1L))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void completeReservation_setsCompletedWhenConfirmed() {
        Reservation reservation = sampleReservation(ReservationStatus.CONFIRMED);
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));

        var response = reservationService.completeReservation(1L);

        assertThat(response.status()).isEqualTo(ReservationStatus.COMPLETED);
    }

    @Test
    void cancelReservation_allowsPendingOrConfirmedOnly() {
        Reservation reservation = sampleReservation(ReservationStatus.CANCELLED);
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));

        assertThatThrownBy(() -> reservationService.cancelReservation(1L))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("Only pending or confirmed");
    }

    @Test
    void cancelReservation_setsCancelledWhenAllowed() {
        Reservation reservation = sampleReservation(ReservationStatus.CONFIRMED);
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));

        var response = reservationService.cancelReservation(1L);

        assertThat(response.status()).isEqualTo(ReservationStatus.CANCELLED);
    }

    private Reservation sampleReservation(ReservationStatus status) {
        Reservation r = new Reservation(
                table,
                customer,
                LocalDate.now().plusDays(1).atTime(12, 0),
                LocalDate.now().plusDays(1).atTime(13, 0),
                2,
                status,
                LocalDateTime.now()
        );
        return r;
    }
}
