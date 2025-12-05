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
import java.util.Locale;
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
        Customer customer = loadCustomer(request.getCustomerId());
        RestaurantTable table = loadTable(request.getRestaurantTableId());
        validateCapacity(request, table);
        validateBusinessHours(table, request.getStartTime());
        validateNotInPast(request.getReservationDate(), request.getStartTime());
        ensureNoConflict(table.getId(), request.getReservationDate(), request.getStartTime());

        Reservation reservation = ReservationMapper.fromRequest(request, customer, table);
        Reservation saved = reservationRepository.save(reservation);
        return ReservationMapper.toResponse(saved);
    }

    public List<ReservationResponse> listReservations(Long customerId, String status, LocalDate date) {
        List<Reservation> all = reservationRepository.findAll();
        return all.stream()
            .filter(res -> customerId == null || (res.getCustomer() != null && customerId.equals(res.getCustomer().getId())))
            .filter(res -> date == null || date.equals(res.getReservationDate()))
            .filter(res -> {
                if (status == null) {
                    return true;
                }
                try {
                    ReservationStatus target = ReservationStatus.valueOf(status.toUpperCase(Locale.ROOT));
                    return res.getStatus() == target;
                } catch (IllegalArgumentException ex) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown status: " + status);
                }
            })
            .map(ReservationMapper::toResponse)
            .toList();
    }

    public ReservationResponse getReservation(Long id) {
        return ReservationMapper.toResponse(findReservation(id));
    }

    public ReservationResponse cancelReservation(Long id) {
        Reservation reservation = findReservation(id);
        updateStatusOrFail(reservation, ReservationStatus.CANCELLED, List.of(ReservationStatus.PENDING, ReservationStatus.CONFIRMED),
            "Reservation cannot be cancelled");
        return ReservationMapper.toResponse(reservationRepository.save(reservation));
    }

    public ReservationResponse completeReservation(Long id) {
        Reservation reservation = findReservation(id);
        updateStatusOrFail(reservation, ReservationStatus.COMPLETED, List.of(ReservationStatus.CONFIRMED),
            "Only confirmed reservations can be completed");
        return ReservationMapper.toResponse(reservationRepository.save(reservation));
    }

    public ReservationResponse confirmReservation(Long id) {
        Reservation reservation = findReservation(id);
        updateStatusOrFail(reservation, ReservationStatus.CONFIRMED, List.of(ReservationStatus.PENDING),
            "Only pending reservations can be confirmed");
        return ReservationMapper.toResponse(reservationRepository.save(reservation));
    }

    private Customer loadCustomer(Long customerId) {
        return customerRepository.findById(customerId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found"));
    }

    private RestaurantTable loadTable(Long tableId) {
        return restaurantTableRepository.findById(tableId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Table not found"));
    }

    private void validateCapacity(CreateReservationRequest request, RestaurantTable table) {
        if (request.getPartySize() > table.getCapacity()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Party size exceeds table capacity");
        }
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

    private Reservation findReservation(Long id) {
        return reservationRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reservation not found"));
    }

    private void updateStatusOrFail(Reservation reservation,
                                    ReservationStatus target,
                                    List<ReservationStatus> allowedCurrent,
                                    String conflictMessage) {
        if (!allowedCurrent.contains(reservation.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, conflictMessage);
        }
        reservation.setStatus(target);
    }
}
