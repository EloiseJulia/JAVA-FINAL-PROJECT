package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.CreateReservationRequest;
import com.restaurant.reservation_api.dto.ReservationResponse;
import com.restaurant.reservation_api.entity.Reservation;
import com.restaurant.reservation_api.entity.Restaurant;
import com.restaurant.reservation_api.entity.RestaurantTable;
import com.restaurant.reservation_api.exception.ReservationConflictException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.repository.RestaurantTableRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class ReservationService {

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private RestaurantTableRepository tableRepository;

    public ReservationResponse createReservation(CreateReservationRequest request) {
        LocalDateTime reservationTime = request.getReservationTime();
        LocalDateTime startTime = reservationTime.minusHours(2);
        LocalDateTime endTime = reservationTime.plusHours(2);

        List<RestaurantTable> availableTables = tableRepository.findAvailableTables(
                request.getRestaurantId(), request.getPartySize(), startTime, endTime);

        if (availableTables.isEmpty()) {
            throw new ReservationConflictException("No available tables for the requested time and party size");
        }

        RestaurantTable selectedTable = availableTables.get(0);

        Reservation reservation = new Reservation(
                request.getCustomerName(),
                request.getCustomerPhone(),
                request.getReservationTime(),
                request.getPartySize(),
                selectedTable);

        Reservation savedReservation = reservationRepository.save(reservation);

        return new ReservationResponse(savedReservation);
    }

    public ReservationResponse cancelReservation(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("The reservation does not exist"));

        if (reservation.getStatus() == Reservation.ReservationStatus.CANCELLED) {
            throw new IllegalArgumentException("The reservation is already cancelled");
        }

        reservation.setStatus(Reservation.ReservationStatus.CANCELLED);
        Reservation updatedReservation = reservationRepository.save(reservation);
        return new ReservationResponse(updatedReservation);
    }

    public List<ReservationResponse> getReservationsByPhone(String phone) {
        List<Reservation> reservations = reservationRepository.findByCustomerPhoneOrderByReservationTimeDesc(phone);
        return reservations.stream()
                .map(ReservationResponse::new)
                .collect(Collectors.toList());
    }

    public List<ReservationResponse> getReservationsByDate(LocalDateTime date) {
        LocalDateTime startOfDay = date.with(LocalTime.MIN);
        LocalDateTime endOfDay = date.with(LocalTime.MAX);

        List<Reservation> reservations = reservationRepository.findByReservationTimeBetween(startOfDay, endOfDay);
        return reservations.stream()
                .map(ReservationResponse::new)
                .collect(Collectors.toList());
    }

    public ReservationResponse getReservationById(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("The reservation does not exist"));
        return new ReservationResponse(reservation);
    }

}
