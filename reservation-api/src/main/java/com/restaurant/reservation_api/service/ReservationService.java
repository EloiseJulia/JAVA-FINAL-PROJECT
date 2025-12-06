// src/main/java/com/restaurant/reservation_api/service/ReservationService.java
package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.CreateReservationRequest;
import com.restaurant.reservation_api.exception.*;
import com.restaurant.reservation_api.model.*;
import com.restaurant.reservation_api.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReservationService {

    @Autowired
    private ReservationRepository reservationRepo;
    @Autowired
    private TableRepository tableRepo;
    @Autowired
    private CustomerRepository customerRepo;
    @Autowired
    private RestaurantRepository restaurantRepo;

    @Transactional
    public Reservation createReservation(CreateReservationRequest req) {
        Customer customer = customerRepo.findById(req.customerId())
                .orElseThrow(() -> new NotFoundException("Customer not found"));

        Table table = tableRepo.findById(req.tableId())
                .orElseThrow(() -> new NotFoundException("Table not found"));

        Restaurant restaurant = table.getRestaurant();

        validateBusinessRules(req, table, restaurant);

        Reservation reservation = Reservation.builder()
                .reservationTime(req.reservationTime())
                .guests(req.guests())
                .customer(customer)
                .table(table)
                .status(ReservationStatus.CONFIRMED)
                .build();

        return reservationRepo.save(reservation);
    }

    private void validateBusinessRules(CreateReservationRequest req, Table table, Restaurant r) {
        if (req.reservationTime().isBefore(LocalDateTime.now())) {
            throw new ValidationException("Cannot book in the past");
        }
        if (req.guests() > table.getCapacity()) {
            throw new ValidationException("Guests exceed table capacity");
        }
        var time = req.reservationTime().toLocalTime();
        if (time.isBefore(r.getOpeningTime()) || time.isAfter(r.getClosingTime())) {
            throw new ValidationException("Outside restaurant opening hours");
        }
        if (hasConflict(table, req.reservationTime())) {
            throw new ConflictException("Table already booked at this time");
        }
    }

    private boolean hasConflict(Table table, LocalDateTime time) {
        LocalDateTime start = time.minusHours(1);
        LocalDateTime end = time.plusHours(2);
        return reservationRepo.findByTableAndReservationTimeBetween(table, start, end)
                .stream()
                .anyMatch(r -> r.getStatus() == ReservationStatus.PENDING
                        || r.getStatus() == ReservationStatus.CONFIRMED);
    }

    @Transactional
    public void cancelReservation(Long id) {
        Reservation r = reservationRepo.findById(id)
                .orElseThrow(() -> new NotFoundException("Reservation not found"));

        if (r.getStatus() == ReservationStatus.CANCELLED || r.getStatus() == ReservationStatus.COMPLETED) {
            throw new ConflictException("Reservation already cancelled or completed");
        }
        r.setStatus(ReservationStatus.CANCELLED);
    }

    public List<Reservation> getCustomerReservations(Long customerId) {
        return reservationRepo.findByCustomerId(customerId);
    }
}