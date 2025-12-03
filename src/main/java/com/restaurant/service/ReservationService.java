package com.restaurant.service;

import com.restaurant.dto.request.ReservationRequest;
import com.restaurant.dto.response.ReservationResponse;
import com.restaurant.model.*;
import com.restaurant.repository.CustomerRepository;
import com.restaurant.repository.ReservationRepository;
import com.restaurant.repository.RestaurantRepository;
import com.restaurant.repository.RestaurantTableRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;

@Service
@Transactional
public class ReservationService {
    private final ReservationRepository reservationRepository;
    private final RestaurantRepository restaurantRepository;
    private final RestaurantTableRepository tableRepository;
    private final CustomerRepository customerRepository;

    public ReservationService(ReservationRepository reservationRepository,
            RestaurantRepository restaurantRepository,
            RestaurantTableRepository tableRepository,
            CustomerRepository customerRepository) {
        this.reservationRepository = reservationRepository;
        this.restaurantRepository = restaurantRepository;
        this.tableRepository = tableRepository;
        this.customerRepository = customerRepository;
    }

    public ReservationResponse createReservation(ReservationRequest request) {
        Restaurant restaurant = restaurantRepository.findById(request.getRestaurantId())
                .orElseThrow(() -> new RuntimeException("Restaurant not found"));

        RestaurantTable table = tableRepository.findById(request.getTableId())
                .orElseThrow(() -> new RuntimeException("Table not found"));

        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        validateReservation(request, restaurant, table);

        Reservation reservation = new Reservation(
                restaurant,
                table,
                customer,
                request.getReservationDate(),
                request.getReservationTime(),
                request.getNumberOfGuests());

        reservation.setSpecialRequests(request.getSpecialRequests());
        reservation.setStatus(ReservationStatus.PENDING);

        Reservation saved = reservationRepository.save(reservation);
        return convertToResponse(saved);
    }

    private void validateReservation(ReservationRequest request, Restaurant restaurant, RestaurantTable table) {
        LocalDateTime reservationDateTime = LocalDateTime.of(request.getReservationDate(),
                request.getReservationTime());
        LocalDateTime now = LocalDateTime.now();

        if (reservationDateTime.isBefore(now)) {
            throw new RuntimeException("Cannot make reservation in the past");
        }

        if (request.getReservationTime().isBefore(restaurant.getOpeningTime()) ||
                request.getReservationTime().isAfter(restaurant.getClosingTime().minusHours(1))) {
            throw new RuntimeException("Reservation time must be within restaurant opening hours");
        }

        if (request.getNumberOfGuests() > table.getCapacity()) {
            throw new RuntimeException("Number of guests exceeds table capacity. Max: " + table.getCapacity());
        }

        List<ReservationStatus> excludedStatuses = Arrays.asList(ReservationStatus.CANCELLED);
        List<Reservation> conflictingReservations = reservationRepository.findConflictingReservations(
                table.getId(),
                request.getReservationDate(),
                request.getReservationTime(),
                excludedStatuses);

        if (!conflictingReservations.isEmpty()) {
            throw new RuntimeException("Table is already booked for this time slot");
        }
    }

    public ReservationResponse getReservationById(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Reservation not found with id: " + id));
        return convertToResponse(reservation);
    }

    public List<ReservationResponse> getReservationsByCustomerId(Long customerId) {
        return reservationRepository.findByCustomerId(customerId).stream()
                .map(this::convertToResponse)
                .collect(java.util.stream.Collectors.toList());
    }

    public ReservationResponse cancelReservation(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Reservation not found with id: " + id));

        if (reservation.getStatus() == ReservationStatus.COMPLETED) {
            throw new RuntimeException("Cannot cancel a completed reservation");
        }

        if (reservation.getStatus() == ReservationStatus.CANCELLED) {
            throw new RuntimeException("Reservation is already cancelled");
        }

        reservation.setStatus(ReservationStatus.CANCELLED);
        Reservation updated = reservationRepository.save(reservation);
        return convertToResponse(updated);
    }

    public ReservationResponse confirmReservation(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Reservation not found with id: " + id));

        if (reservation.getStatus() != ReservationStatus.PENDING) {
            throw new RuntimeException("Only pending reservations can be confirmed");
        }

        reservation.setStatus(ReservationStatus.CONFIRMED);
        Reservation updated = reservationRepository.save(reservation);
        return convertToResponse(updated);
    }

    public List<RestaurantTable> checkAvailability(Long restaurantId, LocalDate date, Integer partySize) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new RuntimeException("Restaurant not found"));

        List<RestaurantTable> suitableTables = tableRepository.findByRestaurantIdAndCapacity(restaurantId, partySize);

        List<ReservationStatus> excludedStatuses = Arrays.asList(ReservationStatus.CANCELLED);

        return suitableTables.stream()
                .filter(table -> {
                    List<Reservation> reservations = reservationRepository.findByTableAndDate(
                            table.getId(), date, excludedStatuses);
                    return reservations.size() < 3; // Assume max 3 reservations per table per day
                })
                .collect(java.util.stream.Collectors.toList());
    }

    private ReservationResponse convertToResponse(Reservation reservation) {
        return new ReservationResponse(
                reservation.getId(),
                reservation.getRestaurant().getId(),
                reservation.getTable().getId(),
                reservation.getCustomer().getId(),
                reservation.getReservationDate(),
                reservation.getReservationTime(),
                reservation.getNumberOfGuests(),
                reservation.getStatus().toString(),
                reservation.getSpecialRequests(),
                reservation.getCreatedAt(),
                reservation.getUpdatedAt());
    }
}