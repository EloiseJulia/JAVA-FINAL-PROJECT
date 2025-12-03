package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.CreateReservationRequest;
import com.restaurant.reservation_api.dto.response.ReservationResponse;
import com.restaurant.reservation_api.exception.ConflictException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.model.*;
import com.restaurant.reservation_api.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;

@Service
@Transactional
public class ReservationService {

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private RestaurantTableRepository tableRepository;

    @Autowired
    private CustomerRepository customerRepository;

    /**
     * Create a new reservation with all business rules
     */
    public ReservationResponse createReservation(CreateReservationRequest req) {

        // 1. Find table and customer
        RestaurantTable table = tableRepository.findById(req.tableId())
                .orElseThrow(() -> new ResourceNotFoundException("Table not found: " + req.tableId()));

        Customer customer = customerRepository.findById(req.customerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found: " + req.customerId()));

        // 2. Cannot book in the past
        LocalDateTime bookingDateTime = LocalDateTime.of(req.date(), req.startTime());
        if (bookingDateTime.isBefore(LocalDateTime.now())) {
            throw new ConflictException("Cannot make a reservation in the past");
        }

        // 3. Check restaurant opening hours
        Restaurant restaurant = table.getRestaurant();
        LocalTime open = restaurant.getOpeningTime();
        LocalTime close = restaurant.getClosingTime();
        LocalTime requestedEnd = req.startTime().plusHours(2); // Fixed 2-hour slot

        if (req.startTime().isBefore(open) || requestedEnd.isAfter(close)) {
            throw new ConflictException("Reservation time is outside restaurant opening hours");
        }

        // 4. Check guest count ≤ table capacity
        if (req.guestCount() > table.getCapacity()) {
            throw new ConflictException("Guest count exceeds table capacity (max: " + table.getCapacity() + ")");
        }

        // 5. Check for double booking (same table, overlapping time)
        boolean hasConflict = reservationRepository.existsByTableAndDateAndTimeOverlap(
                table,
                req.date(),
                req.startTime(),
                requestedEnd);

        if (hasConflict) {
            throw new ConflictException("This table is already booked for the selected time");
        }

        // 6. All checks passed → create reservation
        Reservation reservation = new Reservation();
        reservation.setCustomer(customer);
        reservation.setTable(table);
        reservation.setDate(req.date());
        reservation.setStartTime(req.startTime());
        reservation.setEndTime(requestedEnd);
        reservation.setGuestCount(req.guestCount());
        reservation.setStatus(ReservationStatus.CONFIRMED);

        Reservation saved = reservationRepository.save(reservation);

        // Return clean response
        return new ReservationResponse(
                saved.getId(),
                saved.getDate(),
                saved.getStartTime(),
                saved.getEndTime(),
                saved.getGuestCount(),
                saved.getStatus(),
                table.getId(),
                table.getTableNumber(),
                table.getCapacity(),
                customer.getId(),
                customer.getName(),
                customer.getPhone());
    }

    // Get reservation details
    public ReservationResponse getReservationById(Long id) {
        Reservation r = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found: " + id));
        RestaurantTable t = r.getTable();
        Customer c = r.getCustomer();
        return new ReservationResponse(
                r.getId(),
                r.getDate(),
                r.getStartTime(),
                r.getEndTime(),
                r.getGuestCount(),
                r.getStatus(),
                t.getId(),
                t.getTableNumber(),
                t.getCapacity(),
                c.getId(),
                c.getName(),
                c.getPhone());
    }

    // Cancel reservation (only PENDING or CONFIRMED)
    public void cancelReservation(Long id) {
        Reservation r = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));

        if (r.getStatus() == ReservationStatus.CANCELLED || r.getStatus() == ReservationStatus.COMPLETED) {
            throw new ConflictException("Cannot cancel a reservation that is already " + r.getStatus());
        }

        r.setStatus(ReservationStatus.CANCELLED);
        // save automatically due to @Transactional
    }
}
