package com.restaurant.service;

import com.restaurant.dto.request.CreateReservationRequest;
import com.restaurant.exception.ConflictException;
import com.restaurant.exception.ResourceNotFoundException;
import com.restaurant.model.*;
import com.restaurant.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
public class ReservationService {
    private final ReservationRepository reservationRepository;
    private final RestaurantRepository restaurantRepository;
    private final RestaurantTableRepository tableRepository;
    private final CustomerRepository customerRepository;

    public static final int DEFAULT_DURATION_MINUTES = 120; // 2 hours

    public ReservationService(ReservationRepository reservationRepository, RestaurantRepository restaurantRepository, RestaurantTableRepository tableRepository, CustomerRepository customerRepository) {
        this.reservationRepository = reservationRepository;
        this.restaurantRepository = restaurantRepository;
        this.tableRepository = tableRepository;
        this.customerRepository = customerRepository;
    }

    @Transactional
    public Reservation create(CreateReservationRequest req) {
        if (req == null) {
            throw new com.restaurant.exception.BusinessException("CreateReservationRequest is required");
        }
        if (req.restaurantId == null || req.restaurantId <= 0) {
            throw new com.restaurant.exception.BusinessException("restaurantId is required and must be > 0");
        }
        if (req.tableId == null || req.tableId <= 0) {
            throw new com.restaurant.exception.BusinessException("tableId is required and must be > 0");
        }
        if (req.customerId == null || req.customerId <= 0) {
            throw new com.restaurant.exception.BusinessException("customerId is required and must be > 0");
        }
        if (req.date == null) {
            throw new com.restaurant.exception.BusinessException("date is required");
        }
        if (req.time == null) {
            throw new com.restaurant.exception.BusinessException("time is required");
        }
        if (req.numGuests <= 0) {
            throw new ConflictException("Number of guests must be greater than zero");
        }
        @SuppressWarnings("null")
        var restaurant = restaurantRepository.findById(req.restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));
        @SuppressWarnings("null")
        var table = tableRepository.findById(req.tableId)
                .orElseThrow(() -> new ResourceNotFoundException("Table not found"));
        if (!table.getRestaurant().getId().equals(restaurant.getId())) {
            throw new ConflictException("Table does not belong to restaurant");
        }
        @SuppressWarnings("null")
        var customer = customerRepository.findById(req.customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));

        LocalDate date = req.date;
        LocalTime time = req.time;
        if (date.isBefore(LocalDate.now())) {
            throw new ConflictException("Cannot book in the past");
        }
        int duration = req.durationMinutes == null ? DEFAULT_DURATION_MINUTES : req.durationMinutes;
        if (duration <= 0) {
            throw new ConflictException("Duration must be greater than zero");
        }
        if (req.numGuests > table.getCapacity()) {
            throw new ConflictException("Number of guests exceeds table capacity");
        }

        // check opening hours: ensure start >= openTime and end <= closeTime
        LocalDateTime start = LocalDateTime.of(date, time);
        LocalDateTime end = start.plusMinutes(duration);

        LocalTime open = restaurant.getOpenTime();
        LocalTime close = restaurant.getCloseTime();
        if (open == null || close == null) {
            throw new ConflictException("Restaurant operating hours not set");
        }
        LocalDateTime openDt = LocalDateTime.of(date, open);
        LocalDateTime closeDt = LocalDateTime.of(date, close);
        if (start.isBefore(openDt) || end.isAfter(closeDt)) {
            throw new ConflictException("Booking outside opening hours");
        }

        // get existing reservations for the same table on that date with statuses PENDING/CONFIRMED
        List<Reservation> existing = reservationRepository.findByTableAndDateAndStatusIn(table, date, List.of(ReservationStatus.PENDING, ReservationStatus.CONFIRMED));

        // check time overlap
        for (Reservation r : existing) {
            LocalDateTime s2 = LocalDateTime.of(r.getDate(), r.getTime());
            LocalDateTime e2 = s2.plusMinutes(r.getDurationMinutes());
            if (intervalsOverlap(start, end, s2, e2)) {
                throw new ConflictException("Table already booked (time slot overlaps)");
            }
        }

        // create reservation
        var reservation = new Reservation(date, time, req.numGuests, duration, table, customer);
        reservation.setStatus(ReservationStatus.CONFIRMED); // create as CONFIRMED by default
        return reservationRepository.save(reservation);
    }

    @SuppressWarnings("null")
    public Reservation findById(Long id) {
        return reservationRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));
    }

    @Transactional
    public void cancel(Long id) {
        var r = findById(id);
        if (r.getStatus() == ReservationStatus.COMPLETED || r.getStatus() == ReservationStatus.CANCELLED) {
            throw new ConflictException("Cannot cancel completed or already cancelled reservation");
        }
        r.setStatus(ReservationStatus.CANCELLED);
        reservationRepository.save(r);
    }

    public List<Reservation> findByCustomer(Long customerId) {
        return reservationRepository.findByCustomerIdOrderByDateDesc(customerId);
    }

    public List<Reservation> findRestaurantAvailability(Long restaurantId, LocalDate date) {
        return reservationRepository.findByTableRestaurantIdAndDate(restaurantId, date);
    }

    private boolean intervalsOverlap(LocalDateTime start1, LocalDateTime end1, LocalDateTime start2, LocalDateTime end2) {
        // Check if two time intervals overlap: start1 < end2 && start2 < end1
        return start1.isBefore(end2) && start2.isBefore(end1);
    }
}
