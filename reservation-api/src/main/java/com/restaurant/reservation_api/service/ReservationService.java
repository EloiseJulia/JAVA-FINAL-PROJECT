package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.CreateReservationRequest;
import com.restaurant.reservation_api.dto.response.ReservationResponse;
import com.restaurant.reservation_api.exception.ConflictException;
import com.restaurant.reservation_api.exception.InvalidRequestException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.entity.*;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.repository.RestaurantRepository;
import com.restaurant.reservation_api.repository.TableRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class ReservationService {
    private final ReservationRepository reservationRepository;
    private final TableRepository tableRepository;
    private final RestaurantRepository restaurantRepository;
    private final CustomerService customerService;

    private static final int SLOT_MINUTES = 120;

    public ReservationService(ReservationRepository reservationRepository, TableRepository tableRepository,
            RestaurantRepository restaurantRepository, CustomerService customerService) {
        this.reservationRepository = reservationRepository;
        this.tableRepository = tableRepository;
        this.restaurantRepository = restaurantRepository;
        this.customerService = customerService;
    }

    public ReservationResponse create(CreateReservationRequest reservationRequest) {
        LocalDateTime now = LocalDateTime.now();
        if (reservationRequest.getStartTime().isBefore(now))
            throw new InvalidRequestException("Cannot book in the past");

        TableEntity table = tableRepository.findById(reservationRequest.getTableId())
                .orElseThrow(() -> new ResourceNotFoundException("Table not found"));
        Restaurant restaurant = restaurantRepository.findById(reservationRequest.getRestaurantId())
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));
        if (!table.getRestaurant().getId().equals(restaurant.getId()))
            throw new InvalidRequestException("Table does not belong to restaurant");
        if (reservationRequest.getGuests() > table.getCapacity())
            throw new InvalidRequestException("Number of guests exceeds table capacity");

        LocalTime startLocal = reservationRequest.getStartTime().toLocalTime();
        if (startLocal.isBefore(restaurant.getOpenTime()) || startLocal.isAfter(restaurant.getCloseTime()))
            throw new InvalidRequestException("Reservation outside opening hours");

        LocalDateTime endTime = reservationRequest.getStartTime().plus(SLOT_MINUTES, ChronoUnit.MINUTES);
        List<Reservation> conflicts = reservationRepository.findConflicting(table.getId(),
                reservationRequest.getStartTime(), endTime);
        if (!conflicts.isEmpty())
            throw new ConflictException("Selected table is already booked for this time slot");

        Customer customer = customerService.findEntity(reservationRequest.getCustomerId());
        Reservation res = new Reservation(table, customer, reservationRequest.getGuests(),
                reservationRequest.getStartTime(), endTime);
        Reservation saved = reservationRepository.save(res);
        return map(saved);
    }

    public ReservationResponse findById(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));
        return map(reservation);
    }

    public ReservationResponse cancel(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));
        if (reservation.getStatus() != ReservationStatus.PENDING
                && reservation.getStatus() != ReservationStatus.CONFIRMED)
            throw new ConflictException("Only PENDING or CONFIRMED reservations can be cancelled");
        reservation.setStatus(ReservationStatus.CANCELLED);
        return map(reservationRepository.save(reservation));
    }

    public List<ReservationResponse> findByCustomer(Long customerId) {
        return reservationRepository.findByCustomerIdOrderByStartTimeDesc(customerId).stream().map(this::map)
                .collect(java.util.stream.Collectors.toList());
    }

    private ReservationResponse map(Reservation reservation) {
        return new ReservationResponse(reservation.getId(), reservation.getTable().getId(),
                reservation.getCustomer().getId(), reservation.getGuests(),
                reservation.getStartTime(), reservation.getEndTime(), reservation.getStatus());
    }
}
