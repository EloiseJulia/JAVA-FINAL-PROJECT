package com.restaurant.service;

import com.restaurant.dto.request.CreateReservationRequest;
import com.restaurant.dto.response.MonthlyReportResponse;
import com.restaurant.dto.response.ReservationResponse;
import com.restaurant.exception.BadRequestException;
import com.restaurant.exception.ConflictException;
import com.restaurant.exception.NotFoundException;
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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final TableService tableService;
    private final CustomerService customerService;

    public ReservationService(ReservationRepository reservationRepository,
                              TableService tableService,
                              CustomerService customerService) {
        this.reservationRepository = reservationRepository;
        this.tableService = tableService;
        this.customerService = customerService;
    }

    @Transactional(readOnly = true)
    public List<MonthlyReportResponse> getMonthlyReport() {
        return reservationRepository.getMonthlyReportRaw()
                .stream()
                .map(row -> new MonthlyReportResponse(
                        (String) row[0],
                        (String) row[1],
                        ((Number) row[2]).longValue()
                ))
                .toList();
    }

    @Transactional
    public ReservationResponse createReservation(CreateReservationRequest request) {
        TableEntity table = tableService.getTable(request.tableId());
        Customer customer = customerService.getCustomerEntity(request.customerId());
        LocalDateTime start = request.startTime();
        LocalDateTime end = request.endTime();

        // Validate business rules before creation
        validateTimeRange(start, end);
        ensureFuture(start);
        ensureSameDay(start, end);
        ensureWithinOpeningHours(table.getRestaurant(), start, end);
        ensureCapacity(table, request.partySize());
        ensureNoConflicts(table, start, end);

        Reservation reservation = new Reservation(
                table,
                customer,
                start,
                end,
                request.partySize(),
                ReservationStatus.PENDING,
                LocalDateTime.now()
        );
        Reservation saved = reservationRepository.save(reservation);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public ReservationResponse getReservation(Long id) {
        return toResponse(getReservationEntity(id));
    }

    @Transactional
    public ReservationResponse cancelReservation(Long id) {
        Reservation reservation = getReservationEntity(id);
        ReservationStatus status = reservation.getStatus();
        // Rule: Only future/active reservations (PENDING/CONFIRMED) can be cancelled
        if (status != ReservationStatus.PENDING && status != ReservationStatus.CONFIRMED) {
            throw new ConflictException("Only pending or confirmed reservations can be cancelled");
        }
        reservation.setStatus(ReservationStatus.CANCELLED);
        return toResponse(reservation);
    }

    @Transactional(readOnly = true)
    public List<ReservationResponse> getCustomerReservations(Long customerId) {
        customerService.getCustomerEntity(customerId); // ensures customer exists
        return reservationRepository.findByCustomerIdOrderByStartTimeDesc(customerId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public ReservationResponse confirmReservation(Long id) {
        Reservation reservation = getReservationEntity(id);
        // State transition: PENDING -> CONFIRMED
        if (reservation.getStatus() != ReservationStatus.PENDING) {
            throw new ConflictException("Only pending reservations can be confirmed");
        }
        reservation.setStatus(ReservationStatus.CONFIRMED);
        return toResponse(reservation);
    }

    @Transactional
    public ReservationResponse completeReservation(Long id) {
        Reservation reservation = getReservationEntity(id);
        // State transition: CONFIRMED -> COMPLETED
        if (reservation.getStatus() != ReservationStatus.CONFIRMED) {
            throw new ConflictException("Only confirmed reservations can be completed");
        }
        reservation.setStatus(ReservationStatus.COMPLETED);
        
        // --- Fidelity Point Logic ---
        Customer customer = reservation.getCustomer();
        int pointsAwarded = 10; // Award 10 points for a completed reservation
        customer.setLoyaltyPoints(customer.getLoyaltyPoints() + pointsAwarded);
        // No need to explicitly save customer, as it's part of the same transaction
        // --- End Fidelity Point Logic ---

        return toResponse(reservation);
    }

    @Transactional(readOnly = true)
    public Reservation getReservationEntity(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Reservation %d not found".formatted(id)));
    }

    private void validateTimeRange(LocalDateTime start, LocalDateTime end) {
        if (!end.isAfter(start)) {
            throw new BadRequestException("End time must be after start time");
        }
    }

    private void ensureFuture(LocalDateTime start) {
        if (!start.isAfter(LocalDateTime.now())) {
            throw new BadRequestException("Reservations must be scheduled in the future");
        }
    }

    private void ensureSameDay(LocalDateTime start, LocalDateTime end) {
        LocalDate startDate = start.toLocalDate();
        if (!startDate.equals(end.toLocalDate())) {
            throw new BadRequestException("Reservation must start and end on the same day");
        }
    }

    private void ensureWithinOpeningHours(Restaurant restaurant, LocalDateTime start, LocalDateTime end) {
        LocalTime opening = restaurant.getOpeningTime();
        LocalTime closing = restaurant.getClosingTime();
        LocalTime startTime = start.toLocalTime();
        LocalTime endTime = end.toLocalTime();
        if (startTime.isBefore(opening) || endTime.isAfter(closing)) {
            throw new BadRequestException("Reservation must be within restaurant opening hours");
        }
    }

    private void ensureCapacity(TableEntity table, int partySize) {
        if (partySize > table.getCapacity()) {
            throw new ConflictException("Party size exceeds table capacity");
        }
    }

    private void ensureNoConflicts(TableEntity table, LocalDateTime start, LocalDateTime end) {
        boolean hasConflict = reservationRepository.findConflicts(table, start, end).stream().findAny().isPresent();
        if (hasConflict) {
            throw new ConflictException("Table already reserved for the requested time");
        }
    }

    private ReservationResponse toResponse(Reservation reservation) {
        return new ReservationResponse(
                reservation.getId(),
                reservation.getTable().getRestaurant().getId(),
                reservation.getTable().getId(),
                reservation.getCustomer().getId(),
                reservation.getStartTime(),
                reservation.getEndTime(),
                reservation.getPartySize(),
                reservation.getStatus(),
                reservation.getCustomer().getLoyaltyPoints() // Include loyalty points
        );
    }
}