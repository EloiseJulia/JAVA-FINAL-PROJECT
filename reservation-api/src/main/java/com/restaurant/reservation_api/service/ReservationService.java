package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.ReservationRequest;
import com.restaurant.reservation_api.dto.ReservationResponse;
import com.restaurant.reservation_api.entity.*;
import com.restaurant.reservation_api.exception.*;
import com.restaurant.reservation_api.repository.*;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
public class ReservationService {

    private static final int RESERVATION_DURATION_HOURS = 2;

    private final ReservationRepository reservationRepo;
    private final RestaurantRepository restaurantRepo;
    private final TableRepository tableRepo;
    private final CustomerRepository customerRepo;

    public ReservationService(ReservationRepository reservationRepo,
            RestaurantRepository restaurantRepo,
            TableRepository tableRepo,
            CustomerRepository customerRepo) {
        this.reservationRepo = reservationRepo;
        this.restaurantRepo = restaurantRepo;
        this.tableRepo = tableRepo;
        this.customerRepo = customerRepo;
    }

    // create reservation
    public ReservationResponse createReservation(ReservationRequest request) {
        Restaurant restaurant = restaurantRepo.findById(request.getRestaurantId())
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));

        Customer customer = customerRepo.findById(request.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));

        validateReservationTime(restaurant, request.getDateTime());

        RestaurantTable table = findAvailableTable(restaurant, request.getDateTime(), request.getGuestCount());

        Reservation savedReservation = saveNewReservation(customer, table, request.getDateTime(),
                request.getGuestCount());
        return mapToResponse(savedReservation);
    }

    // the right time
    private void validateReservationTime(Restaurant restaurant, LocalDateTime dateTime) {
        LocalTime time = dateTime.toLocalTime();

        if (time.isBefore(restaurant.getOpenTime()) ||
                time.isAfter(restaurant.getCloseTime().minusHours(RESERVATION_DURATION_HOURS))) {
            throw new ConflictException("Restaurant is closed at this time");
        }
    }

    // available table
    private RestaurantTable findAvailableTable(Restaurant restaurant, LocalDateTime dateTime, Integer guests) {
        List<RestaurantTable> candidates = tableRepo.findByRestaurantIdAndCapacityGreaterThanEqual(
                restaurant.getId(), guests);

        for (RestaurantTable table : candidates) {
            if (isTableFree(table, dateTime)) {
                return table;
            }
        }

        throw new ConflictException("No tables available for this time and guest count");
    }

    // table is free
    private boolean isTableFree(RestaurantTable table, LocalDateTime start) {
        LocalDateTime end = start.plusHours(RESERVATION_DURATION_HOURS);

        List<Reservation> conflicts = reservationRepo.findConflictingReservations(table.getId(), start, end);

        return conflicts.isEmpty();
    }

    // save the reservation
    private Reservation saveNewReservation(Customer customer, RestaurantTable table, LocalDateTime time,
            Integer guests) {
        Reservation reservation = new Reservation();
        reservation.setCustomer(customer);
        reservation.setTable(table);
        reservation.setReservationTime(time);
        reservation.setGuestCount(guests);
        reservation.setStatus(ReservationStatus.CONFIRMED);

        return reservationRepo.save(reservation);
    }

    // turn to DTO
    private ReservationResponse mapToResponse(Reservation r) {
        return new ReservationResponse(
                r.getId(),
                r.getTable().getRestaurant().getName(),
                r.getCustomer().getFirstName() + " " + r.getCustomer().getLastName(),
                r.getTable().getTableNumber(),
                r.getReservationTime(),
                r.getGuestCount(),
                r.getStatus());
    }

    // find reservation
    public ReservationResponse getReservationById(Long id) {
        Reservation reservation = reservationRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));
        return mapToResponse(reservation);
    }

    // cancel reservation
    public void cancelReservation(Long id) {
        Reservation reservation = reservationRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));

        // only the reservation don't happen can be cancel
        if (reservation.getReservationTime().isBefore(LocalDateTime.now())) {
            throw new ConflictException("Cannot cancel past reservations");
        }

        // only pending or confirmed booking can cancel
        if (reservation.getStatus() == ReservationStatus.CANCELLED) {
            throw new ConflictException("Reservation is already cancelled");
        }

        reservation.setStatus(ReservationStatus.CANCELLED);
        reservationRepo.save(reservation);
    }

    // find reservation by customer
    public List<ReservationResponse> getCustomerReservations(Long customerId) {
        if (!customerRepo.existsById(customerId)) {
            throw new ResourceNotFoundException("Customer not found");
        }

        return reservationRepo.findByCustomerId(customerId).stream()
                .map(this::mapToResponse)
                .toList();
    }
}