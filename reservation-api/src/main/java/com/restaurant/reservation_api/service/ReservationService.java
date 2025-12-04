package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.ReservationDTO;
import com.restaurant.reservation_api.dto.ReservationRequestDTO;
import com.restaurant.reservation_api.entity.*;
import com.restaurant.reservation_api.exception.ReservationConflictException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.exception.ValidationException;
import com.restaurant.reservation_api.repository.CustomerRepository;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.repository.RestaurantRepository;
import com.restaurant.reservation_api.repository.TableRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReservationService {

    private static final int SLOT_DURATION_HOURS = 2;

    private final ReservationRepository reservationRepository;
    private final TableRepository tableRepository;
    private final CustomerRepository customerRepository;
    private final RestaurantRepository restaurantRepository;

    @Transactional
    public ReservationDTO confirmReservation(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));
        if (reservation.getStatus() != ReservationStatus.PENDING) {
            throw new ValidationException("Only pending reservation can be confirmed");
        }
        reservation.setStatus(ReservationStatus.CONFIRMED);
        return mapToDTO(reservationRepository.save(reservation));
    }

    @Transactional
    public ReservationDTO completeReservation(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));
        if (reservation.getStatus() != ReservationStatus.CONFIRMED) {
            throw new ValidationException("Only confirmed reservation can be completed");
        }
        reservation.setStatus(ReservationStatus.COMPLETED);
        return mapToDTO(reservationRepository.save(reservation));
    }

    public List<ReservationDTO> getCustomerReservationsByUsername(String username) {
        Customer customer = customerRepository.findByEmail(username + "@example.com")
                .orElseThrow(() -> new IllegalArgumentException("Customer not found"));
        return getCustomerReservations(customer.getId());
    }

    @Transactional
    public ReservationDTO createReservation(ReservationRequestDTO request, User user) {
        Customer customer = customerRepository.findByEmail(user.getUsername() + "@example.com")
                .orElseGet(() -> {
                    Customer c = new Customer();
                    c.setName(user.getUsername());
                    c.setEmail(user.getUsername() + "@example.com");
                    c.setPhone("");
                    return customerRepository.save(c);
                });

        validateReservationRequest(request);
        TableEntity table = tableRepository.findById(request.getTableId())
                .orElseThrow(() -> new ResourceNotFoundException("Table not found"));
        Restaurant restaurant = restaurantRepository.findById(request.getRestaurantId())
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));
        checkBusinessRules(table, restaurant, request.getReservationTime(), request.getGuests());

        Reservation reservation = new Reservation();
        reservation.setCustomer(customer);
        reservation.setTable(table);
        reservation.setReservationTime(request.getReservationTime());
        reservation.setGuests(request.getGuests());
        reservation.setStatus(ReservationStatus.PENDING);

        Reservation saved = reservationRepository.save(reservation);
        return mapToDTO(saved);
    }

    public ReservationDTO getReservationById(Long id) {
        return reservationRepository.findById(id)
                                    .map(this::mapToDTO)
                                    .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));
    }

    @Transactional
    public void cancelReservation(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                                    .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));
        if (reservation.getStatus() == ReservationStatus.CANCELLED) {
            throw new ValidationException("Reservation already cancelled");
        }
        reservation.setStatus(ReservationStatus.CANCELLED);
        reservationRepository.save(reservation);
    }

    public List<ReservationDTO> getCustomerReservations(Long customerId) {
        return reservationRepository.findByCustomerId(customerId)
                                    .stream()
                                    .map(this::mapToDTO)
                                    .collect(Collectors.toList());
    }

    public List<Reservation> findOverlappingReservations(Long tableId, LocalDateTime startTime, LocalDateTime endTime) {
        return reservationRepository.findOverlappingReservations(tableId, startTime, endTime);
    }

    private void validateReservationRequest(ReservationRequestDTO request) {
        if (request.getGuests() <= 0) {
            throw new ValidationException("Guests must be at least 1");
        }
    }

    private void checkBusinessRules(TableEntity table, Restaurant restaurant, LocalDateTime time, int guests) {
        if (time.isBefore(LocalDateTime.now())) {
            throw new ValidationException("Cannot book in the past");
        }
        LocalDateTime slotEnd = time.plusHours(SLOT_DURATION_HOURS);
        if (!findOverlappingReservations(table.getId(), time, slotEnd).isEmpty()) {
            throw new ReservationConflictException("Table is already booked for this time slot");
        }
        if (guests > table.getCapacity()) {
            throw new ValidationException("Guests exceed table capacity");
        }
        if (time.toLocalTime().isBefore(restaurant.getOpeningTime()) || slotEnd.toLocalTime().isAfter(restaurant.getClosingTime())) {
            throw new ValidationException("Reservation outside opening hours");
        }
    }

    private ReservationDTO mapToDTO(Reservation reservation) {
        return new ReservationDTO(reservation.getId(), reservation.getCustomer().getId(), reservation.getTable().getId(),
                reservation.getReservationTime(), reservation.getGuests(), reservation.getStatus().name());
    }
}