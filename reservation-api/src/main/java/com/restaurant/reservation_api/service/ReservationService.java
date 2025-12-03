package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.CreateReservationRequest;
import com.restaurant.reservation_api.exception.ConflictException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.model.*;
import com.restaurant.reservation_api.repository.DiningTableRepository;
import com.restaurant.reservation_api.repository.ReservationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReservationService {
    public static final int DEFAULT_SLOT_HOURS = 2;
    private final ReservationRepository reservationRepository;
    private final DiningTableRepository diningTableRepository;
    private final CustomerService customerService;
    private final RestaurantService restaurantService;

    public ReservationService(ReservationRepository reservationRepository,
            DiningTableRepository diningTableRepository,
            CustomerService customerService,
            RestaurantService restaurantService) {
        this.reservationRepository = reservationRepository;
        this.diningTableRepository = diningTableRepository;
        this.customerService = customerService;
        this.restaurantService = restaurantService;
    }

    @Transactional
    public Reservation create(CreateReservationRequest req) {
        if (req.getReservationTime().isBefore(LocalDateTime.now())) {
            throw new ConflictException("Cannot reserve in the past");
        }

        DiningTable table = diningTableRepository.findById(req.getTableId())
                .orElseThrow(() -> new ResourceNotFoundException("Table not found"));
        Customer customer = customerService.getById(req.getCustomerId());
        Restaurant restaurant = table.getRestaurant();

        if (req.getGuests() > table.getCapacity()) {
            throw new ConflictException("Guests exceed table capacity");
        }

        // Opening hours check
        if (req.getReservationTime().toLocalTime().isBefore(restaurant.getOpenTime()) ||
                req.getReservationTime().toLocalTime().isAfter(restaurant.getCloseTime())) {
            throw new ConflictException("Reservation outside opening hours");
        }

        // 重叠检测：任意已存在的活动预订与新预订时间段交叉即冲突
        LocalDateTime newStart = req.getReservationTime();
        LocalDateTime newEnd = newStart.plusHours(DEFAULT_SLOT_HOURS);
        List<Reservation> activeReservations = reservationRepository.findByTableAndStatusIn(table,
                Arrays.asList(ReservationStatus.PENDING, ReservationStatus.CONFIRMED));
        boolean overlap = activeReservations.stream().anyMatch(existing -> {
            LocalDateTime existingStart = existing.getReservationTime();
            LocalDateTime existingEnd = existingStart.plusHours(DEFAULT_SLOT_HOURS);
            return existingStart.isBefore(newEnd) && existingEnd.isAfter(newStart);
        });
        if (overlap) {
            throw new ConflictException("Time slot already booked");
        }

        Reservation r = new Reservation();
        r.setTable(table);
        r.setCustomer(customer);
        r.setReservationTime(req.getReservationTime());
        r.setGuests(req.getGuests());
        r.setStatus(ReservationStatus.PENDING);
        return reservationRepository.save(r);
    }

    public Reservation getById(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));
    }

    @Transactional
    public Reservation cancel(Long id) {
        Reservation r = getById(id);
        if (r.getStatus() == ReservationStatus.COMPLETED) {
            throw new ConflictException("Cannot cancel completed reservation");
        }
        if (r.getStatus() == ReservationStatus.CANCELLED) {
            return r; // already cancelled
        }
        if (!Arrays.asList(ReservationStatus.PENDING, ReservationStatus.CONFIRMED).contains(r.getStatus())) {
            throw new ConflictException("Only PENDING or CONFIRMED can be cancelled");
        }
        r.setStatus(ReservationStatus.CANCELLED);
        return reservationRepository.save(r);
    }

    @Transactional
    public Reservation confirm(Long id) {
        Reservation r = getById(id);
        if (r.getStatus() != ReservationStatus.PENDING) {
            throw new ConflictException("Only PENDING reservations can be confirmed");
        }
        r.setStatus(ReservationStatus.CONFIRMED);
        return reservationRepository.save(r);
    }

    @Transactional
    public Reservation complete(Long id) {
        Reservation r = getById(id);
        if (r.getStatus() != ReservationStatus.CONFIRMED) {
            throw new ConflictException("Only CONFIRMED reservations can be completed");
        }
        r.setStatus(ReservationStatus.COMPLETED);
        return reservationRepository.save(r);
    }
}
