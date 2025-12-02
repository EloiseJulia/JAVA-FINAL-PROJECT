package com.restaurant.reservation.service;

import com.restaurant.reservation.dto.request.CreateReservationRequest;
import com.restaurant.reservation.dto.response.ReservationResponse;
import com.restaurant.reservation.mapper.ReservationMapper;
import com.restaurant.reservation.model.Customer;
import com.restaurant.reservation.model.Reservation;
import com.restaurant.reservation.model.ReservationStatus;
import com.restaurant.reservation.model.RestaurantTable;
import com.restaurant.reservation.repository.CustomerRepository;
import com.restaurant.reservation.repository.ReservationRepository;
import com.restaurant.reservation.repository.RestaurantTableRepository;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ReservationService {

    private static final Duration SLOT_DURATION = Duration.ofHours(2);
    private static final List<ReservationStatus> ACTIVE_STATUSES = List.of(
        ReservationStatus.PENDING,
        ReservationStatus.CONFIRMED
    );

    private final ReservationRepository reservationRepository;
    private final CustomerRepository customerRepository;
    private final RestaurantTableRepository restaurantTableRepository;

    public ReservationService(ReservationRepository reservationRepository,
                              CustomerRepository customerRepository,
                              RestaurantTableRepository restaurantTableRepository) {
        this.reservationRepository = reservationRepository;
        this.customerRepository = customerRepository;
        this.restaurantTableRepository = restaurantTableRepository;
    }

    public ReservationResponse createReservation(CreateReservationRequest request) {
        Customer customer = customerRepository.findById(request.getCustomerId())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found"));
        RestaurantTable table = restaurantTableRepository.findById(request.getRestaurantTableId())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Table not found"));
        if (request.getPartySize() > table.getCapacity()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Party size exceeds table capacity");
        }
        validateBusinessHours(table, request.getStartTime());
        validateNotInPast(request.getReservationDate(), request.getStartTime());
        ensureNoConflict(table.getId(), request.getReservationDate(), request.getStartTime());

        Reservation reservation = ReservationMapper.fromRequest(request, customer, table);
        Reservation saved = reservationRepository.save(reservation);
        return ReservationMapper.toResponse(saved);
    }

    public ReservationResponse getReservation(Long id) {
        Reservation reservation = reservationRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reservation not found"));
        return ReservationMapper.toResponse(reservation);
    }

    public ReservationResponse cancelReservation(Long id) {
        Reservation reservation = reservationRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reservation not found"));
        if (!(reservation.getStatus() == ReservationStatus.PENDING || reservation.getStatus() == ReservationStatus.CONFIRMED)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Reservation cannot be cancelled");
        }
        reservation.setStatus(ReservationStatus.CANCELLED);
        Reservation saved = reservationRepository.save(reservation);
        return ReservationMapper.toResponse(saved);
    }

    public ReservationResponse completeReservation(Long id) {
        Reservation reservation = reservationRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reservation not found"));
        if (reservation.getStatus() != ReservationStatus.CONFIRMED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Only confirmed reservations can be completed");
        }
        reservation.setStatus(ReservationStatus.COMPLETED);
        Reservation saved = reservationRepository.save(reservation);
        return ReservationMapper.toResponse(saved);
    }

    private void validateBusinessHours(RestaurantTable table, LocalTime startTime) {
        if (table.getRestaurant() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Table missing restaurant");
        }
        LocalTime openTime = table.getRestaurant().getOpenTime();
        LocalTime closeTime = table.getRestaurant().getCloseTime();
        if (startTime.isBefore(openTime)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Before opening time");
        }
        LocalTime endTime = startTime.plus(SLOT_DURATION);
        if (endTime.isAfter(closeTime)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Outside business hours");
        }
    }

    private void validateNotInPast(LocalDate date, LocalTime startTime) {
        LocalDateTime startDateTime = LocalDateTime.of(date, startTime);
        if (startDateTime.isBefore(LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot book in the past");
        }
    }

    private void ensureNoConflict(Long tableId, LocalDate date, LocalTime startTime) {
        List<Reservation> reservations = reservationRepository
            .findByRestaurantTableIdAndReservationDateAndStatusIn(tableId, date, ACTIVE_STATUSES);
        LocalTime endTime = startTime.plus(SLOT_DURATION);
        boolean conflict = reservations.stream().anyMatch(existing -> isOverlapping(
            existing.getStartTime(),
            existing.getStartTime().plus(SLOT_DURATION),
            startTime,
            endTime
        ));
        if (conflict) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Table already booked for this slot");
        }
    }

    private boolean isOverlapping(LocalTime aStart, LocalTime aEnd, LocalTime bStart, LocalTime bEnd) {
        return !(bEnd.isBefore(aStart) || bEnd.equals(aStart) || aEnd.isBefore(bStart) || aEnd.equals(bStart));
    }
}
