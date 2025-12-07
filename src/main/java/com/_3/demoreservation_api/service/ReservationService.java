package com._3.demoreservation_api.service;

import com._3.demoreservation_api.dto.CreateReservationRequest;
import com._3.demoreservation_api.dto.ReservationResponse;
import com._3.demoreservation_api.exception.DuplicateResourceException;
import com._3.demoreservation_api.exception.InvalidReservationStatusException;
import com._3.demoreservation_api.exception.ResourceNotFoundException;
import com._3.demoreservation_api.model.*;
import com._3.demoreservation_api.repository.CustomerRepository;
import com._3.demoreservation_api.repository.ReservationRepository;
import com._3.demoreservation_api.repository.TableRepository;
import com._3.demoreservation_api.util.AppConstants;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final CustomerRepository customerRepository;
    private final TableRepository tableRepository;

    public ReservationService(ReservationRepository reservationRepository, CustomerRepository customerRepository, TableRepository tableRepository) {
        this.reservationRepository = reservationRepository;
        this.customerRepository = customerRepository;
        this.tableRepository = tableRepository;
    }

    public List<ReservationResponse> getAllReservations() {
        return reservationRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public ReservationResponse getReservationById(Long id) {
        Reservation reservation = findReservationEntity(id);
        return mapToResponse(reservation);
    }

    public ReservationResponse createReservation(CreateReservationRequest request) {
        Customer customer = findCustomer(request.getCustomerId());
        Table table = findTable(request.getTableId());

        validateCapacity(request.getNumberOfGuests(), table);

        LocalDateTime startTime = request.getStartDateTime();
        LocalDateTime endTime = startTime.plusHours(AppConstants.DEFAULT_DINING_DURATION_HOURS);

        validateAvailability(table.getId(), startTime, endTime);

        Reservation reservation = saveNewReservation(request, customer, table, startTime, endTime);
        return mapToResponse(reservation);
    }

    public ReservationResponse cancelReservation(Long id) {
        Reservation reservation = findReservationEntity(id);

        if (reservation.getStatus() == ReservationStatus.CANCELLED) {
            throw new InvalidReservationStatusException("Reservation is already cancelled");
        }

        if (reservation.getStatus() == ReservationStatus.COMPLETED) {
            throw new InvalidReservationStatusException("Cannot cancel a completed reservation");
        }

        reservation.setStatus(ReservationStatus.CANCELLED);
        Reservation saved = reservationRepository.save(reservation);
        
        return mapToResponse(saved);
    }

    private Customer findCustomer(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + id));
    }

    private Table findTable(Long id) {
        return tableRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Table not found with id: " + id));
    }

    private Reservation findReservationEntity(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with id: " + id));
    }

    private void validateCapacity(Integer guests, Table table) {
        if (guests > table.getCapacity()) {
            throw new IllegalArgumentException("Number of guests exceeds table capacity");
        }
    }

    private void validateAvailability(Long tableId, LocalDateTime startTime, LocalDateTime endTime) {
        List<Reservation> conflicts = reservationRepository.findConflictingReservations(tableId, startTime, endTime);
        if (!conflicts.isEmpty()) {
            throw new DuplicateResourceException("Table is already booked for this time slot");
        }
    }

    private Reservation saveNewReservation(CreateReservationRequest request, Customer customer, Table table, LocalDateTime start, LocalDateTime end) {
        Reservation reservation = new Reservation();
        reservation.setCustomer(customer);
        reservation.setTable(table);
        reservation.setStartDateTime(start);
        reservation.setEndDateTime(end);
        reservation.setNumberOfGuests(request.getNumberOfGuests());
        reservation.setStatus(ReservationStatus.PENDING);
        return reservationRepository.save(reservation);
    }

    private ReservationResponse mapToResponse(Reservation r) {
        return new ReservationResponse(
                r.getId(),
                r.getStartDateTime(),
                r.getEndDateTime(),
                r.getNumberOfGuests(),
                r.getStatus(),
                r.getCustomer().getName(),
                r.getTable().getTableNumber()
        );
    }
}