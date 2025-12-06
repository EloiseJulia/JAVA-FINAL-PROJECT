package com.restaurant.service;

import com.restaurant.dto.*;
import com.restaurant.model.*;
import com.restaurant.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final CustomerRepository customerRepository;
    private final TableRepository tableRepository;

    public ReservationResponse createReservation(CreateReservationRequest request) {
        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new RuntimeException("Customer not found with id: " + request.getCustomerId()));

        RestaurantTable table = tableRepository.findById(request.getTableId())
                .orElseThrow(() -> new RuntimeException("Table not found with id: " + request.getTableId()));

        if (request.getNumberOfGuests() > table.getCapacity()) {
            throw new RuntimeException("Table capacity is " + table.getCapacity() +
                    ", but requested " + request.getNumberOfGuests());
        }

        reservationRepository.findConflictReservation(
                table.getId(),
                request.getReservationDate(),
                request.getReservationTime()
        ).ifPresent(r -> {
            throw new RuntimeException("Table " + table.getTableNumber() +
                    " already booked at " + request.getReservationTime());
        });

        LocalDate today = LocalDate.now();
        if (request.getReservationDate().isBefore(today)) {
            throw new RuntimeException("Cannot book in the past");
        }
        if (request.getReservationDate().equals(today) &&
                request.getReservationTime().isBefore(LocalTime.now())) {
            throw new RuntimeException("Cannot book past time today");
        }

        Restaurant restaurant = table.getRestaurant();
        LocalTime openTime = LocalTime.parse(restaurant.getOpenTime());
        LocalTime closeTime = LocalTime.parse(restaurant.getCloseTime());
        if (request.getReservationTime().isBefore(openTime) ||
                request.getReservationTime().isAfter(closeTime)) {
            throw new RuntimeException("Restaurant is open from " + openTime + " to " + closeTime);
        }

        Reservation reservation = new Reservation();
        reservation.setReservationDate(request.getReservationDate());
        reservation.setReservationTime(request.getReservationTime());
        reservation.setNumberOfGuests(request.getNumberOfGuests());
        reservation.setCustomer(customer);
        reservation.setTable(table);
        reservation.setStatus("PENDING");

        Reservation saved = reservationRepository.save(reservation);
        return convertToResponse(saved);
    }

    public ReservationResponse getReservation(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Reservation not found with id: " + id));
        return convertToResponse(reservation);
    }

    public List<ReservationResponse> getCustomerReservations(Long customerId) {
        List<Reservation> reservations = reservationRepository.findByCustomerId(customerId);
        return reservations.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    public ReservationResponse confirmReservation(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Reservation not found"));
        reservation.setStatus("CONFIRMED");
        Reservation saved = reservationRepository.save(reservation);
        return convertToResponse(saved);
    }

    public ReservationResponse completeReservation(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Reservation not found"));
        reservation.setStatus("COMPLETED");
        Reservation saved = reservationRepository.save(reservation);
        return convertToResponse(saved);
    }

    public ReservationResponse cancelReservation(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Reservation not found"));

        if ("CANCELLED".equals(reservation.getStatus())) {
            throw new RuntimeException("Reservation already cancelled");
        }

        reservation.setStatus("CANCELLED");
        Reservation saved = reservationRepository.save(reservation);
        return convertToResponse(saved);
    }

    private ReservationResponse convertToResponse(Reservation reservation) {
        ReservationResponse response = new ReservationResponse();
        response.setId(reservation.getId());
        response.setReservationDate(reservation.getReservationDate());
        response.setReservationTime(reservation.getReservationTime());
        response.setNumberOfGuests(reservation.getNumberOfGuests());
        response.setStatus(reservation.getStatus());
        response.setCustomerName(reservation.getCustomer().getName());
        response.setCustomerPhone(reservation.getCustomer().getPhone());
        response.setRestaurantName(reservation.getTable().getRestaurant().getName());
        response.setTableNumber(reservation.getTable().getTableNumber());
        response.setTableCapacity(reservation.getTable().getCapacity());
        return response;
    }
}