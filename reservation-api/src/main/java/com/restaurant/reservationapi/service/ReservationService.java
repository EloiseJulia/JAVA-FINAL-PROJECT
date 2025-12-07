package com.restaurant.reservationapi.service;

import com.restaurant.reservationapi.config.ReservationProperties;
import com.restaurant.reservationapi.dto.request.ReservationRequestDTO;
import com.restaurant.reservationapi.dto.response.ReservationResponseDTO;
import com.restaurant.reservationapi.dto.response.RestaurantAvailabilityResponseDTO;
import com.restaurant.reservationapi.dto.response.TableSummaryDTO;
import com.restaurant.reservationapi.exception.BusinessException;
import com.restaurant.reservationapi.exception.ResourceNotFoundException;
import com.restaurant.reservationapi.model.Customer;
import com.restaurant.reservationapi.model.Reservation;
import com.restaurant.reservationapi.model.ReservationStatus;
import com.restaurant.reservationapi.model.Restaurant;
import com.restaurant.reservationapi.model.RestaurantTable;
import com.restaurant.reservationapi.repository.CustomerRepository;
import com.restaurant.reservationapi.repository.ReservationRepository;
import com.restaurant.reservationapi.repository.RestaurantRepository;
import com.restaurant.reservationapi.repository.TableRepository;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final TableRepository tableRepository;
    private final CustomerRepository customerRepository;
    private final RestaurantRepository restaurantRepository;
    private final ReservationProperties reservationProperties;

    @Transactional
    public ReservationResponseDTO createReservation(ReservationRequestDTO request) {
        LocalDateTime reservationTime = request.reservationTime();
        validateReservationTime(reservationTime);
        int slotMinutes = reservationProperties.getSlotDurationMinutes();

        RestaurantTable table = tableRepository.findById(request.tableId())
                .orElseThrow(() -> new ResourceNotFoundException("Table not found with id: " + request.tableId()));
        Customer customer = customerRepository.findById(request.customerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + request.customerId()));

        validateCapacity(table, request.numGuests());
        validateOperatingHours(table.getRestaurant(), reservationTime, slotMinutes);

        LocalDateTime endTime = reservationTime.plusMinutes(slotMinutes);
        boolean hasConflict = reservationRepository.existsConflictingReservation(
                table.getId(), reservationTime, endTime);
        if (hasConflict) {
            throw new BusinessException("Table is already booked for the requested time");
        }

        Reservation reservation = Reservation.builder()
                .table(table)
                .customer(customer)
                .reservationTime(reservationTime)
                .endTime(endTime)
                .durationMinutes(slotMinutes)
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

    @Transactional
    public ReservationResponseDTO cancelReservation(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with id: " + id));
        if (reservation.getStatus() == ReservationStatus.CANCELLED || reservation.getStatus() == ReservationStatus.COMPLETED) {
            throw new BusinessException("Reservation can no longer be cancelled");
        }
        reservation.setStatus(ReservationStatus.CANCELLED);
        Reservation saved = reservationRepository.save(reservation);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<ReservationResponseDTO> getReservationsForCustomer(Long customerId) {
        customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + customerId));
        return reservationRepository.findAllByCustomerIdOrderByReservationTimeDesc(customerId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public RestaurantAvailabilityResponseDTO checkAvailability(Long restaurantId, LocalDateTime reservationTime, int numGuests) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with id: " + restaurantId));
        validateReservationTime(reservationTime);
        int slotMinutes = reservationProperties.getSlotDurationMinutes();
        if (numGuests < 1) {
            throw new BusinessException("Number of guests must be at least 1");
        }
        validateOperatingHours(restaurant, reservationTime, slotMinutes);

        LocalDateTime requestedEnd = reservationTime.plusMinutes(slotMinutes);
        List<TableSummaryDTO> availableTables = restaurant.getTables().stream()
                .filter(table -> table.getCapacity() >= numGuests)
                .filter(table -> !reservationRepository.existsConflictingReservation(table.getId(), reservationTime, requestedEnd))
                .map(table -> new TableSummaryDTO(table.getId(), table.getTableNumber(), table.getCapacity()))
                .toList();

        return new RestaurantAvailabilityResponseDTO(restaurantId, reservationTime, numGuests, availableTables);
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

    private void validateOperatingHours(Restaurant restaurant, LocalDateTime reservationTime, int slotMinutes) {
        LocalTime start = reservationTime.toLocalTime();
        LocalTime end = start.plusMinutes(slotMinutes);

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
                reservation.getEndTime(),
                reservation.getNumGuests(),
                reservation.getDurationMinutes(),
                reservation.getStatus());
    }
}
