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
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with id: " + id));
        return mapToResponse(reservation);
    }

    public ReservationResponse createReservation(CreateReservationRequest request) {
        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));

        Table table = tableRepository.findById(request.getTableId())
                .orElseThrow(() -> new ResourceNotFoundException("Table not found"));

        if (request.getNumberOfGuests() > table.getCapacity()) {
            throw new IllegalArgumentException("Number of guests exceeds table capacity");
        }

        LocalDateTime startTime = request.getStartDateTime();
        LocalDateTime endTime = startTime.plusHours(2);

        List<Reservation> conflicts = reservationRepository.findConflictingReservations(table.getId(), startTime, endTime);
        if (!conflicts.isEmpty()) {
            throw new DuplicateResourceException("Table is already booked for this time slot");
        }

        Reservation reservation = new Reservation();
        reservation.setCustomer(customer);
        reservation.setTable(table);
        reservation.setStartDateTime(startTime);
        reservation.setEndDateTime(endTime);
        reservation.setNumberOfGuests(request.getNumberOfGuests());
        reservation.setStatus(ReservationStatus.PENDING);

        Reservation saved = reservationRepository.save(reservation);

        return mapToResponse(saved);
    }

    public ReservationResponse cancelReservation(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with id: " + id));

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