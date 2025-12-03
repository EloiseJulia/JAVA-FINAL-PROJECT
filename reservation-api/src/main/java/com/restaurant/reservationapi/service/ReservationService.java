package com.restaurant.reservationapi.service;

import com.restaurant.reservationapi.dto.request.CreateReservationRequest;
import com.restaurant.reservationapi.dto.response.ReservationResponse;
import com.restaurant.reservationapi.enums.ReservationStatus;
import com.restaurant.reservationapi.exception.ConflictException;
import com.restaurant.reservationapi.exception.ResourceNotFoundException;
import com.restaurant.reservationapi.model.Customer;
import com.restaurant.reservationapi.model.Reservation;
import com.restaurant.reservationapi.model.RestaurantTable;
import com.restaurant.reservationapi.repository.ReservationRepository;
import com.restaurant.reservationapi.repository.RestaurantTableRepository;
import org.springframework.stereotype.Service;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final RestaurantTableRepository tableRepository;
    private final CustomerService customerService;
    private final DtoMapper mapper;

    private static final Duration DEFAULT_DURATION = Duration.ofHours(2);

    public ReservationService(ReservationRepository reservationRepository,
            RestaurantTableRepository tableRepository,
            CustomerService customerService,
            DtoMapper mapper) {
        this.reservationRepository = reservationRepository;
        this.tableRepository = tableRepository;
        this.customerService = customerService;
        this.mapper = mapper;
    }

    public ReservationResponse createReservation(CreateReservationRequest request) {
        LocalDateTime startTime = request.getStartTime();
        LocalDateTime endTime = startTime.plus(DEFAULT_DURATION);

        RestaurantTable table = tableRepository.findById(request.getTableId())
                .orElseThrow(() -> new ResourceNotFoundException("Table not found with ID: " + request.getTableId()));

        Customer customer = customerService.findCustomerEntityById(request.getCustomerId());

        checkCapacity(request.getPartySize(), table);
        checkRestaurantHours(startTime, table);
        checkDoubleBooking(request.getTableId(), startTime, endTime);

        Reservation reservation = new Reservation();
        reservation.setCustomer(customer);
        reservation.setTable(table);
        reservation.setStartTime(startTime);
        reservation.setEndTime(endTime);
        reservation.setPartySize(request.getPartySize());
        reservation.setStatus(ReservationStatus.PENDING);

        Reservation savedReservation = reservationRepository.save(reservation);
        return mapper.toReservationResponse(savedReservation);
    }

    public ReservationResponse cancelReservation(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with ID: " + reservationId));

        if (reservation.getStatus() == ReservationStatus.CANCELLED ||
                reservation.getStatus() == ReservationStatus.COMPLETED) {
            throw new ConflictException("Only PENDING or CONFIRMED reservations can be cancelled.");
        }

        reservation.setStatus(ReservationStatus.CANCELLED);
        Reservation cancelledReservation = reservationRepository.save(reservation);
        return mapper.toReservationResponse(cancelledReservation);
    }

    public ReservationResponse findReservationById(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with ID: " + reservationId));
        return mapper.toReservationResponse(reservation);
    }

    private void checkCapacity(int partySize, RestaurantTable table) {
        if (partySize > table.getCapacity()) {
            throw new ConflictException(
                    "Party size (" + partySize + ") exceeds table capacity of " + table.getCapacity());
        }
    }

    private void checkRestaurantHours(LocalDateTime startTime, RestaurantTable table) {
        LocalTime reservationTime = startTime.toLocalTime();
        LocalTime opening = table.getRestaurant().getOpeningTime();
        LocalTime closing = table.getRestaurant().getClosingTime();

        if (reservationTime.isBefore(opening) || reservationTime.isAfter(closing)) {
            throw new ConflictException(
                    "Reservation time is outside restaurant operating hours (" + opening + " - " + closing + ").");
        }
    }

    private void checkDoubleBooking(Long tableId, LocalDateTime startTime, LocalDateTime endTime) {
        List<Reservation> conflicts = reservationRepository.findConflictingReservations(tableId, startTime, endTime);
        if (!conflicts.isEmpty()) {
            throw new ConflictException("Table " + tableId + " is already booked during this time slot.");
        }
    }
}