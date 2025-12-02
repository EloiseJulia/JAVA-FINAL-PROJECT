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

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class ReservationService {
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
        validateCapacity(request.numberOfGuests(), table);
        validateNoDoubleBooking(request.tableId(), request.reservationDateTime());
    }

    private void validateCapacity(Integer numberOfGuests, Table table) {
        if (numberOfGuests > table.getCapacity()) {
            throw new ValidationException(
                "Number of guests (" + numberOfGuests + ") exceeds table capacity (" + table.getCapacity() + ")"
            );
        }
    }

    private void validateNoDoubleBooking(Long tableId, LocalDateTime reservationDateTime) {
        if (reservationRepository.findConflictingReservation(tableId, reservationDateTime, ACTIVE_STATUSES).isPresent()) {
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

