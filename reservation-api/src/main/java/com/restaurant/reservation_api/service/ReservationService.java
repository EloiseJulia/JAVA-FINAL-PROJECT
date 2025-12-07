package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.ReservationRequestDto;
import com.restaurant.reservation_api.dto.response.ReservationResponseDto;
import com.restaurant.reservation_api.exception.BusinessException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.model.*;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.repository.CustomerRepository;
import com.restaurant.reservation_api.repository.TableEntityRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReservationService {

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private TableEntityRepository tableEntityRepository;

    public ReservationResponseDto createReservation(ReservationRequestDto dto) {
        // Validate that the customer exists
        Customer customer = customerRepository.findById(dto.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + dto.getCustomerId()));

        // Validate that the table exists
        TableEntity table = tableEntityRepository.findById(dto.getTableId())
                .orElseThrow(() -> new ResourceNotFoundException("Table not found with ID: " + dto.getTableId()));

        // Get the restaurant associated with the table (used to read dynamic opening
        // hours)
        Restaurant restaurant = table.getRestaurant();
        if (restaurant == null) {
            throw new BusinessException("Table is not associated with any restaurant.");
        }

        // Validation 1: Reservation time must be in the future
        LocalDateTime now = LocalDateTime.now();
        if (!dto.getReservationTime().isAfter(now)) {
            throw new BusinessException("Reservation time must be in the future.");
        }

        // Validation 2: Business hours restriction — read openingTime / closingTime
        // dynamically from restaurant
        LocalTime reservationTime = dto.getReservationTime().toLocalTime();
        LocalTime openTime = restaurant.getOpeningTime();
        LocalTime closeTime = restaurant.getClosingTime();

        if (reservationTime.isBefore(openTime) || !reservationTime.isBefore(closeTime)) {
            throw new BusinessException(
                    String.format("Reservation must be between %s and %s for restaurant '%s'.",
                            openTime, closeTime, restaurant.getName()));
        }

        // Check if capacity is sufficient
        if (dto.getGuests() > table.getCapacity()) {
            throw new BusinessException("Number of guests exceeds table capacity.");
        }

        // Check for time conflicts (excluding cancelled or completed reservations)
        LocalDateTime start = dto.getReservationTime();
        LocalDateTime end = start.plusHours(2);

        List<ReservationStatus> cancelledStatuses = Arrays.asList(
                ReservationStatus.CANCELLED,
                ReservationStatus.COMPLETED);

        List<Reservation> conflicts = reservationRepository.findConflictingReservations(
                dto.getTableId(), start, end, cancelledStatuses);

        if (!conflicts.isEmpty()) {
            throw new BusinessException("The table is already reserved during the requested time.");
        }

        // Create reservation
        Reservation reservation = new Reservation();
        reservation.setCustomer(customer);
        reservation.setTableEntity(table);
        reservation.setReservationTime(dto.getReservationTime());
        reservation.setGuests(dto.getGuests());
        reservation.setStatus(ReservationStatus.PENDING);

        reservation = reservationRepository.save(reservation);
        return mapToResponseDto(reservation);
    }

    // Get reservation by ID
    public ReservationResponseDto getReservationById(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with ID: " + id));
        return mapToResponseDto(reservation);
    }

    // Get all reservations by customer ID
    public List<ReservationResponseDto> getReservationsByCustomerId(Long customerId) {
        customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + customerId));

        return reservationRepository.findByCustomerIdOrderByReservationTimeDesc(customerId).stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    // Cancel reservation
    public void cancelReservation(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with ID: " + id));

        if (reservation.getStatus() == ReservationStatus.CANCELLED) {
            throw new BusinessException("Reservation is already cancelled.");
        }

        if (!reservation.getReservationTime().isAfter(LocalDateTime.now())) {
            throw new BusinessException("Cannot cancel reservation that has already occurred or is in progress.");
        }

        reservation.setStatus(ReservationStatus.CANCELLED);
        reservationRepository.save(reservation);
    }

    // Shared mapping method
    private ReservationResponseDto mapToResponseDto(Reservation reservation) {
        ReservationResponseDto dto = new ReservationResponseDto();
        dto.setId(reservation.getId());
        dto.setCustomerId(reservation.getCustomer().getId());
        dto.setTableId(reservation.getTableEntity().getId());
        dto.setReservationTime(reservation.getReservationTime());
        dto.setGuests(reservation.getGuests());
        dto.setStatus(reservation.getStatus().name());
        return dto;
    }
}