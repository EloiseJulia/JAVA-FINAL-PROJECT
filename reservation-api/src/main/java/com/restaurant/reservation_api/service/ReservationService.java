package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.CreateReservationRequest;
import com.restaurant.reservation_api.dto.response.ReservationResponse;
import com.restaurant.reservation_api.exception.ConflictException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.model.*;
import com.restaurant.reservation_api.repository.*;
import com.restaurant.reservation_api.util.ValidationUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;

@Service
@Transactional
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final RestaurantTableRepository tableRepository;
    private final CustomerRepository customerRepository;

    @Autowired
    public ReservationService(
            ReservationRepository reservationRepository,
            RestaurantTableRepository tableRepository,
            CustomerRepository customerRepository) {
        this.reservationRepository = reservationRepository;
        this.tableRepository = tableRepository;
        this.customerRepository = customerRepository;
    }

    // =============== 下面代码完全不变，保持最优雅的校验和业务逻辑 ===============

    public ReservationResponse createReservation(CreateReservationRequest req) {

        // Elegant manual validation
        ValidationUtil.requireNonNull(req.customerId(), "Customer ID");
        ValidationUtil.requireNonNull(req.tableId(), "Table ID");
        ValidationUtil.requireNonNull(req.date(), "Reservation date");
        ValidationUtil.requireNonNull(req.startTime(), "Start time");
        ValidationUtil.requireNonNull(req.guestCount(), "Guest count");

        ValidationUtil.requirePositive(req.customerId(), "Customer ID");
        ValidationUtil.requirePositive(req.tableId(), "Table ID");
        ValidationUtil.requirePositive(req.guestCount(), "Guest count");
        ValidationUtil.requireFutureOrPresent(req.date());

        RestaurantTable table = tableRepository.findById(req.tableId())
                .orElseThrow(() -> new ResourceNotFoundException("Table not found"));

        Customer customer = customerRepository.findById(req.customerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));

        Restaurant restaurant = table.getRestaurant();

        LocalDateTime bookingDateTime = LocalDateTime.of(req.date(), req.startTime());
        if (bookingDateTime.isBefore(LocalDateTime.now())) {
            throw new ConflictException("Cannot make a reservation in the past");
        }

        LocalTime open = restaurant.getOpeningTime();
        LocalTime close = restaurant.getClosingTime();
        LocalTime endTime = req.startTime().plusHours(2);

        if (req.startTime().isBefore(open) || endTime.isAfter(close)) {
            throw new ConflictException("Outside restaurant opening hours");
        }

        if (req.guestCount() > table.getCapacity()) {
            throw new ConflictException("Guest count exceeds table capacity");
        }

        boolean hasConflict = reservationRepository.existsByTableAndDateAndTimeOverlap(
                table, req.date(), req.startTime(), endTime);

        if (hasConflict) {
            throw new ConflictException("This table is already booked");
        }

        Reservation reservation = new Reservation();
        reservation.setCustomer(customer);
        reservation.setTable(table);
        reservation.setDate(req.date());
        reservation.setStartTime(req.startTime());
        reservation.setEndTime(endTime);
        reservation.setGuestCount(req.guestCount());
        reservation.setStatus(ReservationStatus.CONFIRMED);

        Reservation saved = reservationRepository.save(reservation);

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

    public ReservationResponse getReservationById(Long id) {
        Reservation r = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));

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

    public void cancelReservation(Long id) {
        Reservation r = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));

        if (r.getStatus() == ReservationStatus.CANCELLED || r.getStatus() == ReservationStatus.COMPLETED) {
            throw new ConflictException("Cannot cancel a reservation that is already " + r.getStatus());
        }

        r.setStatus(ReservationStatus.CANCELLED);
    }
}