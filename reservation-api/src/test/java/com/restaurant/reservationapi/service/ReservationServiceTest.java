package com.restaurant.reservationapi.service;

import com.restaurant.reservationapi.config.AppConstraints;
import com.restaurant.reservationapi.dto.request.CreateReservationRequest;
import com.restaurant.reservationapi.dto.response.ReservationResponse;
import com.restaurant.reservationapi.exception.ConflictException;
import com.restaurant.reservationapi.exception.ResourceNotFoundException;
import com.restaurant.reservationapi.exception.ValidationException;
import com.restaurant.reservationapi.model.*;
import com.restaurant.reservationapi.repository.CustomerRepository;
import com.restaurant.reservationapi.repository.ReservationRepository;
import com.restaurant.reservationapi.repository.TableRepository;
import com.restaurant.reservationapi.util.DtoConverter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private TableRepository tableRepository;

    @Mock
    private DtoConverter dtoConverter;

    @InjectMocks
    private ReservationService reservationService;

    private Customer customer;
    private Restaurant restaurant;
    private DiningTable diningTable;
    private CreateReservationRequest validRequest;
    private Reservation savedReservation;
    private ReservationResponse response;

    private static final LocalDateTime SAFE_FUTURE_TIME = LocalDateTime.of(2025, 12, 10, 19, 0);

    @BeforeEach
    void setUp() {
        customer = new Customer();
        customer.setId(1L);
        customer.setName("John Doe");

        restaurant = new Restaurant();
        restaurant.setOpeningTime(LocalTime.of(9, 0));
        restaurant.setClosingTime(LocalTime.of(22, 0));

        diningTable = new DiningTable();
        diningTable.setId(101L);
        diningTable.setCapacity(4);
        diningTable.setRestaurant(restaurant);

        validRequest = new CreateReservationRequest();
        validRequest.setCustomerId(1L);
        validRequest.setTableId(101L);
        validRequest.setNumberOfGuests(3);
        validRequest.setReservationTime(SAFE_FUTURE_TIME);

        savedReservation = new Reservation(
                SAFE_FUTURE_TIME,
                validRequest.getNumberOfGuests(),
                customer,
                diningTable
        );
        savedReservation.setId(1001L);
        savedReservation.setStatus(ReservationStatus.PENDING);

        response = new ReservationResponse();
    }

    @Test
    void createReservationSuccess() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(tableRepository.findById(101L)).thenReturn(Optional.of(diningTable));
        when(reservationRepository.findConflictingReservations(
                eq(101L), any(), any(), anyList()
        )).thenReturn(Collections.emptyList());
        when(reservationRepository.save(any(Reservation.class))).thenReturn(savedReservation);
        when(dtoConverter.toReservationResponse(savedReservation)).thenReturn(response);

        ReservationResponse result = reservationService.createReservation(validRequest);

        assertThat(result).isEqualTo(response);
        verify(reservationRepository).save(argThat(r ->
                r.getStatus() == ReservationStatus.PENDING &&
                        r.getNumberOfGuests() == 3
        ));
    }

    @Test
    void createReservationPastTimeThrowsValidationException() {
        validRequest.setReservationTime(LocalDateTime.of(2024, 1, 1, 12, 0));

        assertThatThrownBy(() -> reservationService.createReservation(validRequest))
                .isInstanceOf(ValidationException.class)
                .hasMessage("Cannot create a reservation in the past.");
    }

    @Test
    void createReservationCustomerNotFoundThrowsResourceNotFoundException() {
        when(customerRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> reservationService.createReservation(validRequest))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Customer not found");
    }

    @Test
    void createReservationTableNotFoundThrowsResourceNotFoundException() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(tableRepository.findById(101L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> reservationService.createReservation(validRequest))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Dining table not found");
    }

    @Test
    void createReservationGuestCountExceedsCapacityThrowsConflictException() {
        validRequest.setNumberOfGuests(6);
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(tableRepository.findById(101L)).thenReturn(Optional.of(diningTable));

        assertThatThrownBy(() -> reservationService.createReservation(validRequest))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("exceeds table capacity");
    }

    @Test
    void createReservationOutsideOperatingHoursThrowsConflictException() {
        validRequest.setReservationTime(LocalDateTime.of(2025, 12, 10, 8, 0));
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(tableRepository.findById(101L)).thenReturn(Optional.of(diningTable));

        assertThatThrownBy(() -> reservationService.createReservation(validRequest))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("outside restaurant operating hours");
    }

    @Test
    void createReservationTimeConflictThrowsConflictException() {
        LocalDateTime startTime = SAFE_FUTURE_TIME;
        LocalDateTime endTime = startTime.plusHours(AppConstraints.RESERVATION_DURATION_HOURS);

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(tableRepository.findById(101L)).thenReturn(Optional.of(diningTable));
        when(reservationRepository.findConflictingReservations(
                eq(101L),
                eq(startTime),
                eq(endTime),
                argThat(statuses ->
                        statuses.contains(ReservationStatus.PENDING) ||
                                statuses.contains(ReservationStatus.CONFIRMED)
                )
        )).thenReturn(Arrays.asList(new Reservation()));

        assertThatThrownBy(() -> reservationService.createReservation(validRequest))
                .isInstanceOf(ConflictException.class)
                .hasMessage("This table is already booked for the selected time slot.");
    }

    @Test
    void cancelReservationSuccess() {
        Reservation existing = new Reservation();
        existing.setId(2000L);
        existing.setStatus(ReservationStatus.PENDING);
        existing.setReservationTime(SAFE_FUTURE_TIME.plusDays(1));
        existing.setCustomer(customer);
        existing.setTable(diningTable);

        when(reservationRepository.findById(2000L)).thenReturn(Optional.of(existing));
        when(reservationRepository.save(any(Reservation.class))).thenReturn(existing);
        when(dtoConverter.toReservationResponse(existing)).thenReturn(response);

        ReservationResponse result = reservationService.cancelReservation(2000L);

        assertThat(result).isEqualTo(response);
        assertThat(existing.getStatus()).isEqualTo(ReservationStatus.CANCELLED);
    }

    @Test
    void cancelReservationAlreadyCancelledThrowsConflictException() {
        Reservation cancelled = mockReservation(ReservationStatus.CANCELLED);
        when(reservationRepository.findById(2000L)).thenReturn(Optional.of(cancelled));

        assertThatThrownBy(() -> reservationService.cancelReservation(2000L))
                .isInstanceOf(ConflictException.class)
                .hasMessage("Reservation is already cancelled.");
    }

    @Test
    void cancelReservationCompletedThrowsConflictException() {
        Reservation completed = mockReservation(ReservationStatus.COMPLETED);
        when(reservationRepository.findById(2000L)).thenReturn(Optional.of(completed));

        assertThatThrownBy(() -> reservationService.cancelReservation(2000L))
                .isInstanceOf(ConflictException.class)
                .hasMessage("Completed reservations cannot be cancelled.");
    }

    @Test
    void cancelReservationNotFoundThrowsResourceNotFoundException() {
        when(reservationRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> reservationService.cancelReservation(999L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Reservation not found");
    }

    private Reservation mockReservation(ReservationStatus status) {
        Reservation r = new Reservation();
        r.setId(2000L);
        r.setStatus(status);
        r.setReservationTime(SAFE_FUTURE_TIME.plusDays(1));
        r.setCustomer(customer);
        r.setTable(diningTable);
        return r;
    }
}
