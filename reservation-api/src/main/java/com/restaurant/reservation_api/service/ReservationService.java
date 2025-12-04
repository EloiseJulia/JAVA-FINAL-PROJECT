package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.CreateReservationRequest;
import com.restaurant.reservation_api.dto.response.ReservationResponse;
import com.restaurant.reservation_api.exception.ConflictException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.exception.ValidationException;
import com.restaurant.reservation_api.model.Customer;
import com.restaurant.reservation_api.model.Reservation;
import com.restaurant.reservation_api.model.ReservationStatus;
import com.restaurant.reservation_api.model.Table;
import com.restaurant.reservation_api.repository.CustomerRepository;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.repository.TableRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class ReservationService {
    private static final int RESERVATION_SLOT_HOURS = 2;
    private static final List<ReservationStatus> ACTIVE_STATUSES = List.of(
        ReservationStatus.PENDING,
        ReservationStatus.CONFIRMED
    );

    private final ReservationRepository reservationRepository;
    private final CustomerRepository customerRepository;
    private final TableRepository tableRepository;

    public ReservationService(
        ReservationRepository reservationRepository,
        CustomerRepository customerRepository,
        TableRepository tableRepository
    ) {
        this.reservationRepository = reservationRepository;
        this.customerRepository = customerRepository;
        this.tableRepository = tableRepository;
    }

    public ReservationResponse createReservation(CreateReservationRequest request) {
        Customer customer = findCustomerById(request.customerId());
        Table table = findTableById(request.tableId());
        validateReservationRequest(request, table);

        Reservation reservation = new Reservation(
            customer,
            table,
            request.reservationDateTime(),
            request.numberOfGuests()
        );
        Reservation saved = reservationRepository.save(reservation);
        return mapToResponse(saved);
    }

    @Transactional(readOnly = true)
    public ReservationResponse getReservationById(Long id) {
        Reservation reservation = findReservationById(id);
        return mapToResponse(reservation);
    }

    public void cancelReservation(Long id) {
        Reservation reservation = findReservationById(id);
        validateCancellation(reservation);
        reservation.setStatus(ReservationStatus.CANCELLED);
        reservationRepository.save(reservation);
    }

    public ReservationResponse confirmReservation(Long id) {
        Reservation reservation = findReservationById(id);
        validateConfirmation(reservation);
        reservation.setStatus(ReservationStatus.CONFIRMED);
        Reservation saved = reservationRepository.save(reservation);
        return mapToResponse(saved);
    }

    public ReservationResponse completeReservation(Long id) {
        Reservation reservation = findReservationById(id);
        validateCompletion(reservation);
        reservation.setStatus(ReservationStatus.COMPLETED);
        Reservation saved = reservationRepository.save(reservation);
        return mapToResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<ReservationResponse> getReservationsByCustomerId(Long customerId) {
        findCustomerById(customerId);
        return reservationRepository.findReservationsByCustomerOrderByDateDesc(customerId).stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
    }

    private Customer findCustomerById(Long id) {
        return customerRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + id));
    }

    private Table findTableById(Long id) {
        return tableRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Table not found with id: " + id));
    }

    private Reservation findReservationById(Long id) {
        return reservationRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with id: " + id));
    }

    private void validateReservationRequest(CreateReservationRequest request, Table table) {
        validateNotInPast(request.reservationDateTime());
        validateWithinOpeningHours(request.reservationDateTime(), table);
        validateCapacity(request.numberOfGuests(), table);
        validateNoDoubleBooking(table.getId(), request.reservationDateTime());
    }

    private void validateNotInPast(LocalDateTime reservationDateTime) {
        if (reservationDateTime.isBefore(LocalDateTime.now())) {
            throw new ValidationException("Reservation date and time must be in the future");
        }
    }

    private void validateWithinOpeningHours(LocalDateTime reservationDateTime, Table table) {
        LocalTime reservationTime = reservationDateTime.toLocalTime();
        LocalTime openingTime = table.getRestaurant().getOpeningTime();
        LocalTime closingTime = table.getRestaurant().getClosingTime();
        if (openingTime == null || closingTime == null) {
            throw new ValidationException("Restaurant opening hours are not configured");
        }
        if (reservationTime.isBefore(openingTime)) {
            throw new ValidationException("Reservation time is before restaurant opening time");
        }
        LocalTime latestStartTime = closingTime.minusHours(RESERVATION_SLOT_HOURS);
        if (reservationTime.isAfter(latestStartTime)) {
            throw new ValidationException("Reservation time is too late for restaurant closing time");
        }
    }

    private void validateCapacity(Integer numberOfGuests, Table table) {
        if (numberOfGuests > table.getCapacity()) {
            throw new ValidationException(
                "Number of guests (" + numberOfGuests + ") exceeds table capacity (" + table.getCapacity() + ")"
            );
        }
    }

    private void validateNoDoubleBooking(Long tableId, LocalDateTime reservationDateTime) {
        LocalDate date = reservationDateTime.toLocalDate();
        LocalDateTime slotStart = LocalDateTime.of(date, reservationDateTime.toLocalTime());
        LocalDateTime slotEnd = slotStart.plusHours(RESERVATION_SLOT_HOURS);
        if (!reservationRepository
            .findOverlappingReservations(tableId, slotStart, slotEnd, ACTIVE_STATUSES)
            .isEmpty()) {
            throw new ConflictException("Table is already reserved at this time");
        }
    }

    private void validateCancellation(Reservation reservation) {
        if (reservation.getStatus() == ReservationStatus.CANCELLED) {
            throw new ConflictException("Reservation is already cancelled");
        }
        if (reservation.getStatus() == ReservationStatus.COMPLETED) {
            throw new ConflictException("Cannot cancel a completed reservation");
        }
    }

    private void validateConfirmation(Reservation reservation) {
        if (reservation.getStatus() != ReservationStatus.PENDING) {
            throw new ConflictException("Only pending reservations can be confirmed");
        }
    }

    private void validateCompletion(Reservation reservation) {
        if (reservation.getStatus() == ReservationStatus.CANCELLED) {
            throw new ConflictException("Cannot complete a cancelled reservation");
        }
        if (reservation.getStatus() == ReservationStatus.COMPLETED) {
            throw new ConflictException("Reservation is already completed");
        }
    }

    private ReservationResponse mapToResponse(Reservation reservation) {
        return new ReservationResponse(
            reservation.getId(),
            reservation.getCustomer().getId(),
            reservation.getCustomer().getName(),
            reservation.getCustomer().getEmail(),
            reservation.getTable().getId(),
            reservation.getTable().getTableNumber(),
            reservation.getTable().getRestaurant().getId(),
            reservation.getTable().getRestaurant().getName(),
            reservation.getReservationDateTime(),
            reservation.getNumberOfGuests(),
            reservation.getStatus()
        );
    }
}

