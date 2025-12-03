package com.restaurant.service;

import com.restaurant.dto.request.ReservationRequest;
import com.restaurant.dto.response.ReservationResponse;
import com.restaurant.exception.ResourceNotFoundException;
import com.restaurant.exception.ValidationException;
import com.restaurant.exception.ConflictException;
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

    private static final int MIN_ADVANCE_HOURS = 1;
    private static final int MAX_ADVANCE_DAYS = 30;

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
        Restaurant restaurant = findRestaurantById(request.getRestaurantId());
        RestaurantTable table = findTableById(request.getTableId());
        Customer customer = findCustomerById(request.getCustomerId());

        validateReservation(request, restaurant, table);

        Reservation reservation = buildReservation(request, restaurant, table, customer);
        Reservation saved = reservationRepository.save(reservation);

        return convertToResponse(saved);
    }

    private Restaurant findRestaurantById(Long restaurantId) {
        return restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Restaurant not found with id: " + restaurantId));
    }

    private RestaurantTable findTableById(Long tableId) {
        return tableRepository.findById(tableId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Table not found with id: " + tableId));
    }

    private Customer findCustomerById(Long customerId) {
        return customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Customer not found with id: " + customerId));
    }

    private void validateReservation(ReservationRequest request, Restaurant restaurant, RestaurantTable table) {
        validateTimeConstraints(request, restaurant);
        validateCapacity(request, table);
        validateBookingConflicts(request, table);
    }

    private void validateTimeConstraints(ReservationRequest request, Restaurant restaurant) {
        LocalDateTime reservationDateTime = LocalDateTime.of(
                request.getReservationDate(),
                request.getReservationTime());
        LocalDateTime now = LocalDateTime.now();

        validatePastReservation(reservationDateTime, now);
        validateOpeningHours(request, restaurant);
        validateAdvanceBooking(reservationDateTime, now);
    }

    private void validatePastReservation(LocalDateTime reservationDateTime, LocalDateTime now) {
        if (reservationDateTime.isBefore(now)) {
            throw new ValidationException("Cannot make reservation in the past");
        }
    }

    private void validateOpeningHours(ReservationRequest request, Restaurant restaurant) {
        LocalTime openingTime = restaurant.getOpeningTime();
        LocalTime closingTime = restaurant.getClosingTime();
        LocalTime reservationTime = request.getReservationTime();

        if (reservationTime.isBefore(openingTime) ||
                reservationTime.isAfter(closingTime.minusHours(1))) {
            throw new ValidationException(
                    "Reservation time must be within restaurant opening hours (" +
                            openingTime + " - " + closingTime + ")");
        }
    }

    private void validateAdvanceBooking(LocalDateTime reservationDateTime, LocalDateTime now) {
        long hoursDifference = java.time.Duration.between(now, reservationDateTime).toHours();

        if (hoursDifference < MIN_ADVANCE_HOURS) {
            throw new ValidationException(
                    "Reservations must be made at least " + MIN_ADVANCE_HOURS + " hour in advance");
        }

        if (hoursDifference > MAX_ADVANCE_DAYS * 24) {
            throw new ValidationException(
                    "Reservations can only be made up to " + MAX_ADVANCE_DAYS + " days in advance");
        }
    }

    private void validateCapacity(ReservationRequest request, RestaurantTable table) {
        int requestedGuests = request.getNumberOfGuests();
        int tableCapacity = table.getCapacity();

        if (requestedGuests > tableCapacity) {
            throw new ValidationException(
                    "Number of guests (" + requestedGuests +
                            ") exceeds table capacity. Max: " + tableCapacity);
        }

        if (requestedGuests < 1) {
            throw new ValidationException("Number of guests must be at least 1");
        }
    }

    private void validateBookingConflicts(ReservationRequest request, RestaurantTable table) {
        List<ReservationStatus> excludedStatuses = Arrays.asList(ReservationStatus.CANCELLED);

        List<Reservation> conflictingReservations = reservationRepository.findConflictingReservations(
                table.getId(),
                request.getReservationDate(),
                request.getReservationTime(),
                excludedStatuses);

        if (!conflictingReservations.isEmpty()) {
            throw new ConflictException("Table is already booked for this time slot");
        }
    }

    private Reservation buildReservation(ReservationRequest request, Restaurant restaurant,
            RestaurantTable table, Customer customer) {
        Reservation reservation = new Reservation(
                restaurant,
                table,
                customer,
                request.getReservationDate(),
                request.getReservationTime(),
                request.getNumberOfGuests());

        reservation.setSpecialRequests(request.getSpecialRequests());
        reservation.setStatus(ReservationStatus.PENDING);

        return reservation;
    }

    public ReservationResponse getReservationById(Long id) {
        Reservation reservation = findReservationById(id);
        return convertToResponse(reservation);
    }

    private Reservation findReservationById(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Reservation not found with id: " + id));
    }

    public List<ReservationResponse> getReservationsByCustomerId(Long customerId) {
        return reservationRepository.findByCustomerId(customerId).stream()
                .map(this::convertToResponse)
                .collect(java.util.stream.Collectors.toList());
    }

    public ReservationResponse cancelReservation(Long id) {
        Reservation reservation = findReservationById(id);
        validateCancellation(reservation);

        reservation.setStatus(ReservationStatus.CANCELLED);
        Reservation updated = reservationRepository.save(reservation);

        return convertToResponse(updated);
    }

    private void validateCancellation(Reservation reservation) {
        if (reservation.getStatus() == ReservationStatus.COMPLETED) {
            throw new ConflictException("Cannot cancel a completed reservation");
        }

        if (reservation.getStatus() == ReservationStatus.CANCELLED) {
            throw new ConflictException("Reservation is already cancelled");
        }
    }

    public ReservationResponse confirmReservation(Long id) {
        Reservation reservation = findReservationById(id);
        validateConfirmation(reservation);

        reservation.setStatus(ReservationStatus.CONFIRMED);
        Reservation updated = reservationRepository.save(reservation);

        return convertToResponse(updated);
    }

    private void validateConfirmation(Reservation reservation) {
        if (reservation.getStatus() != ReservationStatus.PENDING) {
            throw new ConflictException("Only pending reservations can be confirmed");
        }
    }

    public List<RestaurantTable> checkAvailability(Long restaurantId, LocalDate date, Integer partySize) {
        Restaurant restaurant = findRestaurantById(restaurantId);

        List<RestaurantTable> suitableTables = tableRepository.findByRestaurantIdAndCapacity(
                restaurantId, partySize);

        List<ReservationStatus> excludedStatuses = Arrays.asList(ReservationStatus.CANCELLED);

        return suitableTables.stream()
                .filter(table -> isTableAvailable(table, date, excludedStatuses))
                .collect(java.util.stream.Collectors.toList());
    }

    private boolean isTableAvailable(RestaurantTable table, LocalDate date,
            List<ReservationStatus> excludedStatuses) {
        List<Reservation> reservations = reservationRepository.findByTableAndDate(
                table.getId(), date, excludedStatuses);

        final int MAX_RESERVATIONS_PER_DAY = 3;
        return reservations.size() < MAX_RESERVATIONS_PER_DAY;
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