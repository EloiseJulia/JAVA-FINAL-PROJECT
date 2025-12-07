package com.restaurant.service;

import com.restaurant.dto.request.CreateReservationRequest;
import com.restaurant.dto.response.ReservationResponse;
import com.restaurant.exception.BusinessException;
import com.restaurant.exception.NotFoundException;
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
                .orElseThrow(() -> new NotFoundException("Customer not found"));

        TableEntity table = tableRepository.findById(request.getTableId())
                .orElseThrow(() -> new NotFoundException("Table not found"));

        if (request.getNumberOfGuests() > table.getCapacity()) {
            throw new BusinessException("Number of guests exceeds table capacity", "VALIDATION_ERROR");
        }

        if (reservationRepository.existsConflictingReservation(
                request.getTableId(),
                request.getReservationDate(),
                request.getReservationTime())) {
            throw new BusinessException("Time slot already booked", "CONFLICT");
        }

        if (request.getReservationDate().isBefore(LocalDate.now()) ||
                (request.getReservationDate().equals(LocalDate.now()) &&
                        request.getReservationTime().isBefore(LocalTime.now()))) {
            throw new BusinessException("Cannot book past time", "VALIDATION_ERROR");
        }

        Restaurant restaurant = table.getRestaurant();
        if (!isWithinBusinessHours(
                request.getReservationTime(),
                restaurant.getOpenTime(),
                restaurant.getCloseTime())) {
            throw new BusinessException("Outside business hours", "VALIDATION_ERROR");
        }

        Reservation reservation = new Reservation();
        reservation.setReservationDate(request.getReservationDate());
        reservation.setReservationTime(request.getReservationTime());
        reservation.setNumberOfGuests(request.getNumberOfGuests());
        reservation.setCustomer(customer);
        reservation.setTable(table);
        reservation.setStatus(ReservationStatus.PENDING);

        Reservation saved = reservationRepository.save(reservation);
        return convertToResponse(saved);
    }

    public ReservationResponse cancelReservation(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new NotFoundException("Reservation not found"));

        if (reservation.getStatus() == ReservationStatus.CANCELLED) {
            throw new BusinessException("Reservation already cancelled", "CONFLICT");
        }
        if (reservation.getStatus() == ReservationStatus.COMPLETED) {
            throw new BusinessException("Cannot cancel completed reservation", "CONFLICT");
        }

        reservation.setStatus(ReservationStatus.CANCELLED);
        Reservation saved = reservationRepository.save(reservation);
        return convertToResponse(saved);
    }

    public List<ReservationResponse> getCustomerReservations(Long customerId) {
        List<Reservation> reservations = reservationRepository
                .findByCustomerIdOrderByReservationDateDesc(customerId);
        return reservations.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    public ReservationResponse getReservationById(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Reservation not found"));
        return convertToResponse(reservation);
    }

    public List<ReservationResponse> getAllReservations() {
        List<Reservation> reservations = reservationRepository.findAll();
        return reservations.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    private boolean isWithinBusinessHours(LocalTime time, String open, String close) {
        LocalTime openTime = LocalTime.parse(open);
        LocalTime closeTime = LocalTime.parse(close);
        return !time.isBefore(openTime) && !time.isAfter(closeTime);
    }

    private ReservationResponse convertToResponse(Reservation reservation) {
        ReservationResponse response = new ReservationResponse();
        response.setId(reservation.getId());
        response.setReservationDate(reservation.getReservationDate());
        response.setReservationTime(reservation.getReservationTime());
        response.setNumberOfGuests(reservation.getNumberOfGuests());
        response.setStatus(reservation.getStatus().toString());
        response.setCustomerName(reservation.getCustomer().getName());
        response.setCustomerPhone(reservation.getCustomer().getPhone());
        response.setRestaurantName(reservation.getTable().getRestaurant().getName());
        response.setTableNumber(reservation.getTable().getTableNumber());
        return response;
    }
}