package com.restaurant.reservationapi.service;

import com.restaurant.reservationapi.dto.request.ReservationRequestDTO;
import com.restaurant.reservationapi.dto.response.ReservationResponseDTO;
import com.restaurant.reservationapi.exception.BusinessException;
import com.restaurant.reservationapi.exception.ResourceNotFoundException;
import com.restaurant.reservationapi.model.Customer;
import com.restaurant.reservationapi.model.Reservation;
import com.restaurant.reservationapi.model.ReservationStatus;
import com.restaurant.reservationapi.model.Restaurant;
import com.restaurant.reservationapi.model.RestaurantTable;
import com.restaurant.reservationapi.repository.CustomerRepository;
import com.restaurant.reservationapi.repository.ReservationRepository;
import com.restaurant.reservationapi.repository.TableRepository;
import java.time.LocalDateTime;
import java.time.LocalTime;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ReservationService {

    private static final int SLOT_MINUTES = 120;

    private final ReservationRepository reservationRepository;
    private final TableRepository tableRepository;
    private final CustomerRepository customerRepository;

    @Transactional
    public ReservationResponseDTO createReservation(ReservationRequestDTO request) {
        LocalDateTime reservationTime = request.reservationTime();
        validateReservationTime(reservationTime);

        RestaurantTable table = tableRepository.findById(request.tableId())
                .orElseThrow(() -> new ResourceNotFoundException("Table not found with id: " + request.tableId()));
        Customer customer = customerRepository.findById(request.customerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + request.customerId()));

        validateCapacity(table, request.numGuests());
        validateOperatingHours(table.getRestaurant(), reservationTime);

        LocalDateTime endTime = reservationTime.plusMinutes(SLOT_MINUTES);
        boolean hasConflict = reservationRepository.existsConflictingReservation(
                table.getId(), reservationTime, endTime, SLOT_MINUTES);
        if (hasConflict) {
            throw new BusinessException("Table is already booked for the requested time");
        }

        Reservation reservation = Reservation.builder()
                .table(table)
                .customer(customer)
                .reservationTime(reservationTime)
                .numGuests(request.numGuests())
                .status(ReservationStatus.PENDING)
                .build();

        Reservation saved = reservationRepository.save(reservation);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public ReservationResponseDTO getReservation(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with id: " + id));
        return toResponse(reservation);
    }

    private void validateReservationTime(LocalDateTime reservationTime) {
        if (reservationTime.isBefore(LocalDateTime.now())) {
            throw new BusinessException("Reservation time must be in the future");
        }
    }

    private void validateCapacity(RestaurantTable table, int numGuests) {
        if (numGuests > table.getCapacity()) {
            throw new BusinessException("Number of guests exceeds table capacity");
        }
    }

    private void validateOperatingHours(Restaurant restaurant, LocalDateTime reservationTime) {
        LocalTime start = reservationTime.toLocalTime();
        LocalTime end = start.plusMinutes(SLOT_MINUTES);

        boolean startsBeforeOpen = start.isBefore(restaurant.getOpenTime());
        boolean endsAfterClose = end.isAfter(restaurant.getCloseTime());
        if (startsBeforeOpen || endsAfterClose) {
            throw new BusinessException("Reservation time is outside restaurant operating hours");
        }
    }

    private ReservationResponseDTO toResponse(Reservation reservation) {
        return new ReservationResponseDTO(
                reservation.getId(),
                reservation.getCustomer().getId(),
                reservation.getTable().getId(),
                reservation.getReservationTime(),
                reservation.getNumGuests(),
                reservation.getStatus());
    }
}
