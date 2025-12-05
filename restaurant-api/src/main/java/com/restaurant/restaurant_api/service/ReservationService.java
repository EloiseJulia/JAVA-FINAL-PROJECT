package com.restaurant.restaurant_api.service;

import com.restaurant.restaurant_api.dto.CreateReservationRequest;
import com.restaurant.restaurant_api.dto.ReservationResponse;
import com.restaurant.restaurant_api.exception.ConflictException;
import com.restaurant.restaurant_api.exception.ResourceNotFoundException;
import com.restaurant.restaurant_api.exception.ValidationException;
import com.restaurant.restaurant_api.model.*;
import com.restaurant.restaurant_api.repository.ReservationRepository;
import com.restaurant.restaurant_api.util.TimeSlotHelper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final CustomerService customerService;
    private final RestaurantService restaurantService;

    public ReservationService(
            ReservationRepository reservationRepository,
            CustomerService customerService,
            RestaurantService restaurantService) {
        this.reservationRepository = reservationRepository;
        this.customerService = customerService;
        this.restaurantService = restaurantService;
    }

    @Transactional
    public ReservationResponse createReservation(CreateReservationRequest request) {
        // 1. 获取资源
        Customer customer = customerService.getCustomerById(request.customerId());
        ReservationTable table = restaurantService.getTableById(request.tableId());

        // ✅ 关键：显式检查 restaurant 是否为空
        if (table.getRestaurant() == null) {
            throw new ValidationException("Table is not associated with any restaurant");
        }
        Restaurant restaurant = table.getRestaurant();

        // 2. 业务规则校验（顺序：时间 → 容量 → 营业时间）
        if (request.reservationTime().isBefore(LocalDateTime.now())) {
            throw new ValidationException("Reservation time cannot be in the past");
        }

        if (request.numberOfGuests() > table.getCapacity()) {
            throw new ValidationException(
                    "Number of guests (" + request.numberOfGuests() +
                            ") exceeds table capacity (" + table.getCapacity() + ")");
        }

        LocalTime reservationTime = request.reservationTime().toLocalTime();
        if (reservationTime.isBefore(restaurant.getOpeningTime()) ||
                reservationTime.isAfter(restaurant.getClosingTime())) {
            throw new ValidationException(
                    "Reservation time must be between " +
                            restaurant.getOpeningTime() + " and " + restaurant.getClosingTime());
        }

        // 3. 冲突检查（唯一一次！）
        LocalDateTime slotStart = TimeSlotHelper.roundDownToNearestHour(request.reservationTime(), 2);
        LocalDateTime slotEnd = slotStart.plusHours(2);

        if (reservationRepository.existsByTableAndTimeOverlap(table.getId(), slotStart, slotEnd)) {
            throw new ConflictException("Table is already booked for this time slot");
        }

        // 4. 保存预约
        Reservation reservation = new Reservation();
        reservation.setCustomer(customer);
        reservation.setTable(table);
        reservation.setReservationTime(slotStart);
        reservation.setNumberOfGuests(request.numberOfGuests());
        reservation.setStatus(ReservationStatus.CONFIRMED);
        reservation = reservationRepository.save(reservation);

        return toResponse(reservation);
    }

    public ReservationResponse getReservation(Long id) {
        if (id == null) {
            throw new ValidationException("Reservation ID cannot be null");
        }
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with ID: " + id));
        return toResponse(reservation);
    }

    @Transactional
    public void cancelReservation(Long id) {
        if (id == null) {
            throw new ValidationException("Reservation ID cannot be null");
        }
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with ID: " + id));

        if (reservation.getStatus() == ReservationStatus.CANCELLED ||
                reservation.getStatus() == ReservationStatus.COMPLETED) {
            throw new ConflictException("Cannot cancel a reservation that is already " + reservation.getStatus());
        }

        reservation.setStatus(ReservationStatus.CANCELLED);
        reservationRepository.save(reservation);
    }

    public List<ReservationResponse> getReservationsByCustomerId(Long customerId) {
        customerService.getCustomerById(customerId); // 确保客户存在
        return reservationRepository.findByCustomerId(customerId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    private ReservationResponse toResponse(Reservation reservation) {
        return new ReservationResponse(
                reservation.getId(),
                reservation.getReservationTime(),
                reservation.getNumberOfGuests(),
                reservation.getStatus(),
                reservation.getCustomer().getName(),
                reservation.getTable().getRestaurant().getName(),
                reservation.getTable().getTableNumber());
    }

    @Transactional
    public ReservationResponse completeReservation(Long id) {
        if (id == null) {
            throw new ValidationException("Reservation ID cannot be null");
        }

        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));

        // ✅ 只允许 CONFIRMED 状态转为 COMPLETED
        if (reservation.getStatus() != ReservationStatus.CONFIRMED) {
            throw new ConflictException("Only CONFIRMED reservations can be completed");
        }

        reservation.setStatus(ReservationStatus.COMPLETED);
        reservation = reservationRepository.save(reservation);
        return toResponse(reservation);
    }
}