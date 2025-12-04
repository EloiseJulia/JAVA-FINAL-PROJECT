package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.exception.ConflictException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.dto.request.CreateReservationRequest;
import com.restaurant.reservation_api.model.*;
import com.restaurant.reservation_api.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;

@Service
public class ReservationService {
    public static final int DEFAULT_SLOT_HOURS = 2;

    private final ReservationRepository reservationRepository;
    private final DiningTableRepository diningTableRepository;
    private final CustomerService customerService;

    public ReservationService(ReservationRepository reservationRepository,
            DiningTableRepository diningTableRepository,
            CustomerService customerService) {
        this.reservationRepository = reservationRepository;
        this.diningTableRepository = diningTableRepository;
        this.customerService = customerService;
    }

    @Transactional
    public Reservation create(Long tableId, Long customerId, LocalDateTime time, int guests) {
        DiningTable table = diningTableRepository.findById(tableId)
                .orElseThrow(() -> new ResourceNotFoundException("Table not found"));
        Customer customer = customerService.getById(customerId);
        Restaurant restaurant = table.getRestaurant();

        if (guests < 1 || guests > table.getCapacity()) {
            throw new ConflictException("capacity exceeded");
        }

        if (time.isBefore(LocalDateTime.now())) {
            throw new ConflictException("past time not allowed");
        }

        // opening hours
        LocalTime start = time.toLocalTime();
        LocalTime end = start.plusHours(DEFAULT_SLOT_HOURS);
        if (start.isBefore(restaurant.getOpenTime()) || end.isAfter(restaurant.getCloseTime())) {
            throw new ConflictException("outside opening hours");
        }

        // overlap detection
        LocalDate date = time.toLocalDate();
        LocalDateTime newStart = time;
        LocalDateTime newEnd = time.plusHours(DEFAULT_SLOT_HOURS);
        List<ReservationStatus> active = Arrays.asList(ReservationStatus.PENDING, ReservationStatus.CONFIRMED);
        List<Reservation> existing = reservationRepository.findByTableAndStatusIn(table, active);
        boolean conflict = existing.stream().anyMatch(r -> {
            LocalDateTime s = r.getReservationTime();
            LocalDateTime e = r.getReservationTime().plusHours(DEFAULT_SLOT_HOURS);
            return s.toLocalDate().equals(date) && s.isBefore(newEnd) && e.isAfter(newStart);
        });
        if (conflict) {
            throw new ConflictException("table already booked");
        }

        Reservation reservation = new Reservation();
        reservation.setTable(table);
        reservation.setCustomer(customer);
        reservation.setReservationTime(time);
        reservation.setGuests(guests);
        reservation.setStatus(ReservationStatus.PENDING);
        return reservationRepository.save(reservation);
    }

    public Reservation create(CreateReservationRequest req) {
        if (req == null) {
            throw new IllegalArgumentException("request cannot be null");
        }
        if (req.getTableId() == null || req.getCustomerId() == null || req.getReservationTime() == null
                || req.getGuests() == null) {
            throw new IllegalArgumentException("missing required fields");
        }
        // Past time check first to satisfy tests that expect Conflict before repo
        // access
        if (req.getReservationTime().isBefore(LocalDateTime.now())) {
            throw new ConflictException("past time not allowed");
        }
        return create(req.getTableId(), req.getCustomerId(), req.getReservationTime(), req.getGuests());
    }

    @Transactional
    public Reservation cancel(Long id) {
        Reservation r = find(id);
        if (r.getStatus() == ReservationStatus.COMPLETED) {
            throw new ConflictException("cannot cancel completed reservation");
        }
        if (r.getStatus() == ReservationStatus.CANCELLED) {
            return r; // do not save again
        }
        r.setStatus(ReservationStatus.CANCELLED);
        return reservationRepository.save(r);
    }

    @Transactional
    public Reservation confirm(Long id) {
        Reservation r = find(id);
        if (r.getStatus() != ReservationStatus.PENDING) {
            throw new ConflictException("only pending can be confirmed");
        }
        r.setStatus(ReservationStatus.CONFIRMED);
        return reservationRepository.save(r);
    }

    @Transactional
    public Reservation complete(Long id) {
        Reservation r = find(id);
        if (r.getStatus() != ReservationStatus.CONFIRMED) {
            throw new ConflictException("only confirmed can be completed");
        }
        r.setStatus(ReservationStatus.COMPLETED);
        return reservationRepository.save(r);
    }

    public Reservation find(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));
    }
}
