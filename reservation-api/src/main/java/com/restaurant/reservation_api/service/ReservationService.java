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

    private static final int RESERVATION_DURATION_HOURS = 2;

    @Autowired
    public ReservationService(
            ReservationRepository reservationRepository,
            RestaurantTableRepository tableRepository,
            CustomerRepository customerRepository) {
        this.reservationRepository = reservationRepository;
        this.tableRepository = tableRepository;
        this.customerRepository = customerRepository;
    }

    public ReservationResponse createReservation(CreateReservationRequest req) {
        // 验证基本输入
        validateRequest(req);

        // 获取相关实体
        RestaurantTable table = getTableById(req.tableId());
        Customer customer = getCustomerById(req.customerId());
        Restaurant restaurant = table.getRestaurant();

        // 验证业务规则
        validateBusinessRules(req, table, customer, restaurant);

        // 构建并保存预订
        Reservation reservation = buildReservation(req, table, customer);
        Reservation saved = reservationRepository.save(reservation);

        // 转换为响应DTO
        return convertToResponse(saved, table, customer);
    }

    private void validateRequest(CreateReservationRequest req) {
        ValidationUtil.requireNonNull(req.customerId(), "Customer ID");
        ValidationUtil.requireNonNull(req.tableId(), "Table ID");
        ValidationUtil.requireNonNull(req.date(), "Reservation date");
        ValidationUtil.requireNonNull(req.startTime(), "Start time");
        ValidationUtil.requireNonNull(req.guestCount(), "Guest count");

        ValidationUtil.requirePositive(req.customerId(), "Customer ID");
        ValidationUtil.requirePositive(req.tableId(), "Table ID");
        ValidationUtil.requirePositive(req.guestCount(), "Guest count");
        ValidationUtil.requireFutureOrPresent(req.date());
    }

    private RestaurantTable getTableById(Long tableId) {
        return tableRepository.findById(tableId)
                .orElseThrow(() -> new ResourceNotFoundException("Table not found"));
    }

    private Customer getCustomerById(Long customerId) {
        return customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
    }

    private void validateBusinessRules(CreateReservationRequest req, RestaurantTable table, Customer customer,
            Restaurant restaurant) {
        LocalDateTime bookingDateTime = LocalDateTime.of(req.date(), req.startTime());
        if (bookingDateTime.isBefore(LocalDateTime.now())) {
            throw new ConflictException("Cannot make a reservation in the past");
        }

        LocalTime open = restaurant.getOpeningTime();
        LocalTime close = restaurant.getClosingTime();
        LocalTime endTime = req.startTime().plusHours(RESERVATION_DURATION_HOURS);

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
    }

    private Reservation buildReservation(CreateReservationRequest req, RestaurantTable table, Customer customer) {
        LocalTime endTime = req.startTime().plusHours(RESERVATION_DURATION_HOURS);

        Reservation reservation = new Reservation();
        reservation.setCustomer(customer);
        reservation.setTable(table);
        reservation.setDate(req.date());
        reservation.setStartTime(req.startTime());
        reservation.setEndTime(endTime);
        reservation.setGuestCount(req.guestCount());
        reservation.setStatus(ReservationStatus.CONFIRMED);

        return reservation;
    }

    private ReservationResponse convertToResponse(Reservation saved, RestaurantTable table, Customer customer) {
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
        Reservation reservation = getReservationEntityById(id);
        RestaurantTable table = reservation.getTable();
        Customer customer = reservation.getCustomer();

        return new ReservationResponse(
                reservation.getId(),
                reservation.getDate(),
                reservation.getStartTime(),
                reservation.getEndTime(),
                reservation.getGuestCount(),
                reservation.getStatus(),
                table.getId(),
                table.getTableNumber(),
                table.getCapacity(),
                customer.getId(),
                customer.getName(),
                customer.getPhone());
    }

    private Reservation getReservationEntityById(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));
    }

    public void cancelReservation(Long id) {
        Reservation reservation = getReservationEntityById(id);

        validateReservationCancellation(reservation);
        reservation.setStatus(ReservationStatus.CANCELLED);
    }

    private void validateReservationCancellation(Reservation reservation) {
        if (reservation.getStatus() == ReservationStatus.CANCELLED ||
                reservation.getStatus() == ReservationStatus.COMPLETED) {
            throw new ConflictException("Cannot cancel a reservation that is already " + reservation.getStatus());
        }
    }
}