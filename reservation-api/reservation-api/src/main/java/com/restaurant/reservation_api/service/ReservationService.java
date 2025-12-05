package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.CreateReservationRequest;
import com.restaurant.reservation_api.dto.request.UpdateReservationStatusRequest;
import com.restaurant.reservation_api.dto.response.ReservationResponse;
import com.restaurant.reservation_api.exception.ConflictException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.exception.ValidationException;
import com.restaurant.reservation_api.mapper.ReservationMapper;
import com.restaurant.reservation_api.model.Customer;
import com.restaurant.reservation_api.model.DiningTable;
import com.restaurant.reservation_api.model.Reservation;
import com.restaurant.reservation_api.model.ReservationStatus;
import com.restaurant.reservation_api.repository.CustomerRepository;
import com.restaurant.reservation_api.repository.DiningTableRepository;
import com.restaurant.reservation_api.repository.ReservationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
@Transactional
public class ReservationService {

    private static final Set<ReservationStatus> ACTIVE_STATUSES = EnumSet.of(ReservationStatus.PENDING,
            ReservationStatus.CONFIRMED);

    private final ReservationRepository reservationRepository;
    private final DiningTableRepository diningTableRepository;
    private final CustomerRepository customerRepository;
    private final ReservationTimePolicy reservationTimePolicy;

    public ReservationService(ReservationRepository reservationRepository,
            DiningTableRepository diningTableRepository,
            CustomerRepository customerRepository,
            ReservationTimePolicy reservationTimePolicy) {
        this.reservationRepository = reservationRepository;
        this.diningTableRepository = diningTableRepository;
        this.customerRepository = customerRepository;
        this.reservationTimePolicy = reservationTimePolicy;
    }

    public ReservationResponse createReservation(CreateReservationRequest request) {
        DiningTable table = findDiningTable(request.getTableId());
        Customer customer = findCustomer(request.getCustomerId());
        validatePartySize(table, request.getPartySize());
        LocalDateTime start = LocalDateTime.of(request.getDate(), request.getStartTime());
        LocalDateTime end = reservationTimePolicy.calculateEnd(start);
        validateReservationWindow(table, start, end);
        ensureNoConflicts(table, start, end);
        Reservation reservation = new Reservation();
        reservation.setDiningTable(table);
        reservation.setCustomer(customer);
        reservation.setPartySize(request.getPartySize());
        reservation.setReservationStart(start);
        reservation.setReservationEnd(end);
        reservation.setStatus(ReservationStatus.PENDING);
        reservation.setNotes(request.getNotes());
        reservation.setCreatedAt(LocalDateTime.now());
        Reservation saved = reservationRepository.save(reservation);
        return ReservationMapper.toReservationResponse(saved);
    }

    @Transactional(readOnly = true)
    public ReservationResponse getReservation(Long reservationId) {
        Reservation reservation = findReservation(reservationId);
        return ReservationMapper.toReservationResponse(reservation);
    }

    @Transactional(readOnly = true)
    public List<ReservationResponse> searchReservations(Long restaurantId, LocalDate date, ReservationStatus status) {
        LocalDateTime start = null;
        LocalDateTime end = null;
        if (date != null) {
            start = date.atStartOfDay();
            end = start.plusDays(1);
        }
        return reservationRepository.search(restaurantId, start, end, status)
                .stream()
                .map(ReservationMapper::toReservationResponse)
                .toList();
    }

    public ReservationResponse updateStatus(Long reservationId, UpdateReservationStatusRequest request) {
        Reservation reservation = findReservation(reservationId);
        ReservationStatus target = request.getStatus();
        if (reservation.getStatus() == target) {
            return ReservationMapper.toReservationResponse(reservation);
        }
        validateStatusTransition(reservation.getStatus(), target);
        reservation.setStatus(target);
        return ReservationMapper.toReservationResponse(reservation);
    }

    public ReservationResponse cancelReservation(Long reservationId) {
        Reservation reservation = findReservation(reservationId);
        if (!ACTIVE_STATUSES.contains(reservation.getStatus())) {
            throw new ConflictException("Only pending or confirmed reservations can be cancelled");
        }
        reservation.setStatus(ReservationStatus.CANCELLED);
        return ReservationMapper.toReservationResponse(reservation);
    }

    private Reservation findReservation(Long reservationId) {
        Optional<Reservation> reservation = reservationRepository.findById(reservationId);
        return reservation.orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));
    }

    private DiningTable findDiningTable(Long tableId) {
        Optional<DiningTable> table = diningTableRepository.findById(tableId);
        return table.orElseThrow(() -> new ResourceNotFoundException("Dining table not found"));
    }

    private Customer findCustomer(Long customerId) {
        Optional<Customer> customer = customerRepository.findById(customerId);
        return customer.orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
    }

    private void validatePartySize(DiningTable table, int partySize) {
        if (partySize > table.getCapacity()) {
            throw new ValidationException("Party size exceeds table capacity");
        }
    }

    private void validateReservationWindow(DiningTable table, LocalDateTime start, LocalDateTime end) {
        if (start.isBefore(LocalDateTime.now())) {
            throw new ValidationException("Cannot create reservations in the past");
        }
        if (!reservationTimePolicy.isWithinOperatingHours(table.getRestaurant(), start, end)) {
            throw new ValidationException("Reservation must fall within restaurant opening hours");
        }
    }

    private void ensureNoConflicts(DiningTable table, LocalDateTime start, LocalDateTime end) {
        boolean conflict = !reservationRepository.findConflicts(table.getId(), start, end, ACTIVE_STATUSES).isEmpty();
        if (conflict) {
            throw new ConflictException("Table is already booked for the selected slot");
        }
    }

    private void validateStatusTransition(ReservationStatus current, ReservationStatus target) {
        switch (current) {
            case PENDING -> {
                if (target != ReservationStatus.CONFIRMED && target != ReservationStatus.CANCELLED) {
                    throw new ConflictException("Invalid status transition from PENDING");
                }
            }
            case CONFIRMED -> {
                if (target != ReservationStatus.CANCELLED && target != ReservationStatus.COMPLETED) {
                    throw new ConflictException("Invalid status transition from CONFIRMED");
                }
            }
            case CANCELLED, COMPLETED -> {
                throw new ConflictException("Reservation status cannot be changed once finalised");
            }
            default -> throw new ConflictException("Unsupported reservation status");
        }
    }
}
