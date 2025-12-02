package com.restaurant.service;

import com.restaurant.dto.CreateReservationRequest;
import com.restaurant.entity.*;
import com.restaurant.exception.*;
import com.restaurant.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReservationService {
    private final ReservationRepository reservationRepo;
    private final TableRepository tableRepo;
    private final CustomerRepository customerRepo;
    private static final int DURATION_HOURS = 2;

    public ReservationService(ReservationRepository r, TableRepository t, CustomerRepository c) {
        this.reservationRepo = r;
        this.tableRepo = t;
        this.customerRepo = c;
    }

    @Transactional
    public Reservation createReservation(CreateReservationRequest req) {
        Customer customer = getCustomer(req.getCustomerId());
        RestaurantTable table = getTable(req.getTableId());

        validateCapacity(table, req.getNumberOfGuests());
        validateOpeningHours(table.getRestaurant(), req.getReservationTime());
        checkAvailability(table, req.getReservationTime());

        return saveReservation(customer, table, req);
    }

    @Transactional
    public void cancelReservation(Long id) {
        Reservation res = reservationRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));
        if (res.getStatus() == ReservationStatus.COMPLETED ||
                res.getStatus() == ReservationStatus.CANCELLED) {
            throw new BusinessException("Cannot cancel completed/cancelled reservation");
        }
        res.setStatus(ReservationStatus.CANCELLED);
        reservationRepo.save(res);
    }

    public List<Reservation> getHistory(Long customerId) {
        if (!customerRepo.existsById(customerId)) {
            throw new ResourceNotFoundException("Customer not found");
        }
        return reservationRepo.findByCustomerId(customerId);
    }

    // --- Private Helpers (<25 lines rule) ---

    private Customer getCustomer(Long id) {
        return customerRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
    }

    private RestaurantTable getTable(Long id) {
        return tableRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Table not found"));
    }

    private void validateCapacity(RestaurantTable table, int guests) {
        if (table.getCapacity() < guests) {
            throw new BusinessException("Table capacity exceeded");
        }
    }

    private void validateOpeningHours(Restaurant restaurant, LocalDateTime time) {
        if (time.toLocalTime().isBefore(restaurant.getOpeningTime()) ||
                time.toLocalTime().plusHours(DURATION_HOURS).isAfter(restaurant.getClosingTime())) {
            throw new BusinessException("Outside opening hours");
        }
    }

    private void checkAvailability(RestaurantTable table, LocalDateTime time) {
        List<Reservation> conflicts = reservationRepo.findByTableIdAndReservationTimeBetween(
                table.getId(), time.minusHours(DURATION_HOURS), time.plusHours(DURATION_HOURS));
        if (conflicts.stream().anyMatch(r -> r.getStatus() != ReservationStatus.CANCELLED)) {
            throw new BusinessException("Table already booked");
        }
    }

    private Reservation saveReservation(Customer c, RestaurantTable t, CreateReservationRequest req) {
        Reservation res = new Reservation();
        res.setCustomer(c);
        res.setTable(t);
        res.setReservationTime(req.getReservationTime());
        res.setNumberOfGuests(req.getNumberOfGuests());
        res.setStatus(ReservationStatus.CONFIRMED);
        return reservationRepo.save(res);
    }
}