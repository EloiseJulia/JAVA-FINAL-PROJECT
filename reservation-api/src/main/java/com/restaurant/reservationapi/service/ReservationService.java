package com.restaurant.reservationapi.service;

import com.restaurant.reservationapi.dto.request.CreateReservationRequest;
import com.restaurant.reservationapi.dto.response.ReservationResponse;
import com.restaurant.reservationapi.exception.ConflictException;
import com.restaurant.reservationapi.exception.ResourceNotFoundException;
import com.restaurant.reservationapi.exception.ValidationException;
import com.restaurant.reservationapi.model.*;
import com.restaurant.reservationapi.repository.CustomerRepository;
import com.restaurant.reservationapi.repository.DiningTableRepository;
import com.restaurant.reservationapi.repository.ReservationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
public class ReservationService {
    private final ReservationRepository reservationRepository;
    private final DiningTableRepository diningTableRepository;
    private final CustomerRepository customerRepository;

    public ReservationService(ReservationRepository reservationRepository, DiningTableRepository diningTableRepository,
            CustomerRepository customerRepository) {
        this.reservationRepository = reservationRepository;
        this.diningTableRepository = diningTableRepository;
        this.customerRepository = customerRepository;
    }

    @Transactional
    public ReservationResponse create(CreateReservationRequest req) {
        java.util.Objects.requireNonNull(req.getTableId(), "tableId must not be null");
        java.util.Objects.requireNonNull(req.getCustomerId(), "customerId must not be null");
        DiningTable table = findTable(req.getTableId());
        Customer customer = findCustomer(req.getCustomerId());

        validateReservation(req, table);
        checkConflicts(table, req.getDate(), req.getTime());

        Reservation reservation = buildReservation(req, table, customer);
        Reservation saved = reservationRepository.save(reservation);
        return toResponse(saved);
    }

    private DiningTable findTable(Long tableId) {
        java.util.Objects.requireNonNull(tableId, "tableId must not be null");
        return diningTableRepository.findById(tableId)
                .orElseThrow(() -> new ResourceNotFoundException("Table not found"));
    }

    private Customer findCustomer(Long customerId) {
        java.util.Objects.requireNonNull(customerId, "customerId must not be null");
        return customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
    }

    private void validateReservation(CreateReservationRequest req, DiningTable table) {
        validateNotInPast(req.getDate(), req.getTime());
        validateOpeningHours(req.getTime(), table.getRestaurant());
        validateCapacity(req.getGuests(), table.getCapacity());
    }

    private void validateNotInPast(LocalDate date, LocalTime time) {
        LocalDateTime requestedTime = LocalDateTime.of(date, time);
        if (requestedTime.isBefore(LocalDateTime.now())) {
            throw new ValidationException("Cannot book in the past");
        }
    }

    private void validateOpeningHours(LocalTime time, Restaurant restaurant) {
        if (time.isBefore(restaurant.getOpeningTime()) || !time.isBefore(restaurant.getClosingTime())) {
            throw new ValidationException("Booking outside opening hours");
        }
    }

    private void validateCapacity(int guests, int capacity) {
        if (guests > capacity) {
            throw new ValidationException("Guests exceed table capacity");
        }
    }

    private void checkConflicts(DiningTable table, LocalDate date, LocalTime time) {
        List<Reservation> conflicts = reservationRepository.findConflicts(table, date, time,
                ReservationStatus.CANCELLED);
        if (!conflicts.isEmpty()) {
            throw new ConflictException("Table already booked for this time");
        }
    }

    private Reservation buildReservation(CreateReservationRequest req, DiningTable table, Customer customer) {
        Reservation r = new Reservation();
        r.setTable(table);
        r.setCustomer(customer);
        r.setDate(req.getDate());
        r.setTime(req.getTime());
        r.setGuests(req.getGuests());
        r.setStatus(ReservationStatus.PENDING);
        return r;
    }

    @Transactional(readOnly = true)
    public ReservationResponse getById(Long id) {
        Reservation r = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));
        return toResponse(r);
    }

    @Transactional
    public ReservationResponse cancel(Long id) {
        Reservation r = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));
        switch (r.getStatus()) {
            case COMPLETED -> throw new ConflictException("Cannot cancel a completed reservation");
            case CANCELLED -> {
                return toResponse(r);
            }
            default -> {
                r.setStatus(ReservationStatus.CANCELLED);
                return toResponse(r);
            }
        }
    }

    @Transactional
    public ReservationResponse confirm(Long id) {
        Reservation r = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));
        switch (r.getStatus()) {
            case CANCELLED -> throw new ConflictException("Cannot confirm a cancelled reservation");
            case COMPLETED -> throw new ConflictException("Cannot confirm a completed reservation");
            case CONFIRMED -> {
                return toResponse(r); // already confirmed
            }
            default -> {
                r.setStatus(ReservationStatus.CONFIRMED);
                return toResponse(r);
            }
        }
    }

    @Transactional
    public ReservationResponse complete(Long id) {
        Reservation r = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));
        if (r.getStatus() == ReservationStatus.CANCELLED) {
            throw new ConflictException("Cannot complete a cancelled reservation");
        }
        if (r.getStatus() != ReservationStatus.CONFIRMED) {
            throw new ConflictException("Only confirmed reservations can be completed");
        }
        r.setStatus(ReservationStatus.COMPLETED);
        return toResponse(r);
    }

    @Transactional(readOnly = true)
    public List<ReservationResponse> byCustomer(Long customerId) {
        return reservationRepository.findByCustomerId(customerId).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<ReservationResponse> all() {
        return reservationRepository.findAll().stream().map(this::toResponse).toList();
    }

    private ReservationResponse toResponse(Reservation r) {
        ReservationResponse resp = new ReservationResponse();
        resp.setId(r.getId());
        resp.setTableId(r.getTable().getId());
        resp.setCustomerId(r.getCustomer().getId());
        resp.setDate(r.getDate());
        resp.setTime(r.getTime());
        resp.setGuests(r.getGuests());
        resp.setStatus(r.getStatus());
        return resp;
    }
}
