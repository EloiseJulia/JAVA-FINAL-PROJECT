package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.constants.ReservationConstants;
import com.restaurant.reservation_api.dto.request.ReservationRequest;
import com.restaurant.reservation_api.dto.response.ReservationResponse;
import com.restaurant.reservation_api.model.Customer;
import com.restaurant.reservation_api.model.Reservation;
import com.restaurant.reservation_api.model.ReservationStatus;
import com.restaurant.reservation_api.model.Table;
import com.restaurant.reservation_api.exception.BusinessRuleException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.repository.CustomerRepository;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.repository.TableRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@Transactional
public class ReservationService {
    private static final String RESERVATION_NOT_FOUND = "Reservation not found with id: %d";
    private static final String CANNOT_CANCEL_RESERVATION = "Cannot cancel reservation with status: %s";
    private static final String TABLE_CAPACITY_EXCEEDED = "Number of guests (%d) exceeds table capacity (%d)";
    private static final String TABLE_ALREADY_BOOKED = "Table is already booked for this time slot";
    private static final String OUTSIDE_OPENING_HOURS = "Reservation time is outside restaurant opening hours";
    private static final String PAST_RESERVATION = "Cannot make reservation in the past";

    private final ReservationRepository reservationRepository;
    private final CustomerRepository customerRepository;
    private final TableRepository tableRepository;

    public ReservationService(ReservationRepository reservationRepository,
            CustomerRepository customerRepository,
            TableRepository tableRepository) {
        this.reservationRepository = reservationRepository;
        this.customerRepository = customerRepository;
        this.tableRepository = tableRepository;
    }

    public ReservationResponse createReservation(ReservationRequest request) {
        validateReservationRequest(request);

        Customer customer = findCustomerById(request.getCustomerId());
        Table table = findTableById(request.getTableId());

        validateCapacity(table, request.getNumberOfGuests());
        validateOpeningHours(table, request.getReservationDateTime());
        validateNoDoubleBooking(table, request.getReservationDateTime());

        Reservation reservation = createReservationEntity(customer, table, request);
        Objects.requireNonNull(reservation, "Reservation cannot be null");
        Reservation savedReservation = reservationRepository.save(reservation);

        return mapToResponse(savedReservation);

    }

    @Transactional(readOnly = true)
    public ReservationResponse getReservationById(Long id) {
        Objects.requireNonNull(id, "Reservation ID cannot be null");
        Reservation reservation = findReservationById(id);
        return mapToResponse(reservation);
    }

    public ReservationResponse cancelReservation(Long id, Long customerId) {
        Objects.requireNonNull(id, "Reservation ID cannot be null");
        Objects.requireNonNull(customerId, "Customer ID cannot be null");
        Reservation reservation = findReservationByIdAndCustomerId(id, customerId);
        validateCancellationAllowed(reservation);

        reservation.setStatus(ReservationStatus.CANCELLED);
        reservation.setCancelledAt(LocalDateTime.now());

        Objects.requireNonNull(reservation, "Reservation cannot be null");
        Reservation cancelledReservation = reservationRepository.save(reservation);
        return mapToResponse(cancelledReservation);
    }

    @Transactional(readOnly = true)
    public List<ReservationResponse> getCustomerReservations(Long customerId) {
        Objects.requireNonNull(customerId, "Customer ID cannot be null");
        findCustomerById(customerId);
        return reservationRepository.findByCustomerId(customerId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private void validateReservationRequest(ReservationRequest request) {
        if (request.getReservationDateTime().isBefore(LocalDateTime.now())) {
            throw new BusinessRuleException(PAST_RESERVATION);
        }
    }

    private Customer findCustomerById(Long id) {
        Objects.requireNonNull(id, "Customer ID cannot be null");
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", id));
    }

    private Table findTableById(Long id) {
        Objects.requireNonNull(id, "Table ID cannot be null");
        return tableRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Table", id));
    }

    private Reservation findReservationById(Long id) {
        Objects.requireNonNull(id, "Reservation ID cannot be null");
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(String.format(RESERVATION_NOT_FOUND, id)));
    }

    private Reservation findReservationByIdAndCustomerId(Long id, Long customerId) {
        Objects.requireNonNull(id, "Reservation ID cannot be null");
        Objects.requireNonNull(customerId, "Customer ID cannot be null");
        return reservationRepository.findByIdAndCustomerId(id, customerId)
                .orElseThrow(() -> new ResourceNotFoundException(String.format(RESERVATION_NOT_FOUND, id)));
    }

    private void validateCapacity(Table table, Integer numberOfGuests) {
        if (numberOfGuests > table.getCapacity()) {
            throw new BusinessRuleException(
                    String.format(TABLE_CAPACITY_EXCEEDED, numberOfGuests, table.getCapacity()));
        }
    }

    private void validateOpeningHours(Table table, LocalDateTime reservationDateTime) {
        LocalTime reservationTime = reservationDateTime.toLocalTime();
        LocalTime openingTime = table.getRestaurant().getOpeningTime();
        LocalTime closingTime = table.getRestaurant().getClosingTime();

        // Check if reservation time is before opening time
        if (reservationTime.isBefore(openingTime)) {
            throw new BusinessRuleException(OUTSIDE_OPENING_HOURS);
        }

        // Check if reservation time is at or after closing time(cannot start at closing time)
        if (!reservationTime.isBefore(closingTime)) {
            throw new BusinessRuleException(OUTSIDE_OPENING_HOURS);
        }

        // Calculate reservation end time
        LocalTime reservationEndTime = reservationTime.plusHours(ReservationConstants.RESERVATION_DURATION_HOURS);

        // Check if reservation end time exceeds closing time
        // If end time wraps to next day (e.g., 23:00 + 2h = 01:00), it's invalid
        // we detect wrap-around by checking if end time is before start time
        boolean wrapsToNextDay = reservationEndTime.isBefore(reservationTime);

        if (wrapsToNextDay) {
            // Reservation wraps to next day,definitely outside opening hours
            throw new BusinessRuleException(OUTSIDE_OPENING_HOURS);
        }

        // If end time exceeds closing time,reject
        if (reservationEndTime.isAfter(closingTime)) {
            throw new BusinessRuleException(OUTSIDE_OPENING_HOURS);
        }
    }

    private void validateNoDoubleBooking(Table table, LocalDateTime reservationDateTime) {
        LocalDateTime slotStart = reservationDateTime;
        LocalDateTime slotEnd = slotStart.plusHours(ReservationConstants.RESERVATION_DURATION_HOURS);

        List<ReservationStatus> activeStatuses = List.of(
                ReservationStatus.PENDING,
                ReservationStatus.CONFIRMED);

        List<Reservation> conflictingReservations = reservationRepository.findConflictingReservations(table.getId(),
                slotStart, slotEnd, activeStatuses);

        if (!conflictingReservations.isEmpty()) {
            throw new BusinessRuleException(TABLE_ALREADY_BOOKED);
        }
    }

    private void validateCancellationAllowed(Reservation reservation) {
        if (reservation.getStatus() != ReservationStatus.PENDING &&
                reservation.getStatus() != ReservationStatus.CONFIRMED) {
            throw new BusinessRuleException(String.format(CANNOT_CANCEL_RESERVATION, reservation.getStatus()));
        }
    }

    private Reservation createReservationEntity(Customer customer, Table table, ReservationRequest request) {
        return new Reservation(customer, table, request.getReservationDateTime(), request.getNumberOfGuests(),
                request.getSpecialRequests());
    }

    private ReservationResponse mapToResponse(Reservation reservation) {
        return new ReservationResponse(
                reservation.getId(),
                reservation.getCustomer().getId(),
                reservation.getCustomer().getFirstName() + " " + reservation.getCustomer().getLastName(),
                reservation.getCustomer().getEmail(),
                reservation.getCustomer().getPhoneNumber(),
                reservation.getTable().getId(),
                reservation.getTable().getTableNumber(),
                reservation.getTable().getRestaurant().getId(),
                reservation.getTable().getRestaurant().getName(),
                reservation.getReservationDateTime(),
                reservation.getNumberOfGuests(),
                reservation.getStatus(),
                reservation.getSpecialRequests(),
                reservation.getCreatedAt(),
                reservation.getCancelledAt());
    }

}
