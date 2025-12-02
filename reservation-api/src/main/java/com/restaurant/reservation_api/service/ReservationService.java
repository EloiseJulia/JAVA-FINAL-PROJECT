package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.CreateReservationRequest;
import com.restaurant.reservation_api.entity.*;
import com.restaurant.reservation_api.exception.BusinessException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.repository.CustomerRepository;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.repository.RestaurantTableRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final CustomerRepository customerRepository;
    private final RestaurantTableRepository tableRepository;

    public ReservationService(ReservationRepository reservationRepository,
                              CustomerRepository customerRepository,
                              RestaurantTableRepository tableRepository) {
        this.reservationRepository = reservationRepository;
        this.customerRepository = customerRepository;
        this.tableRepository = tableRepository;
    }

    @Transactional
    public Reservation createReservation(CreateReservationRequest request) {
        // 1. 查找 Customer (找不到就报错 404)
        Customer customer = customerRepository.findById(Objects.requireNonNull(request.getCustomerId()))
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + request.getCustomerId()));

        // 2. 查找 Table (找不到就报错 404)
        RestaurantTable table = tableRepository.findById(Objects.requireNonNull(request.getTableId()))
                .orElseThrow(() -> new ResourceNotFoundException("Table not found with ID: " + request.getTableId()));

        // 3. 校验人数限制 (Capacity check)
        if (request.getGuestCount() > table.getCapacity()) {
            throw new BusinessException("Table capacity exceeded. Max capacity is " + table.getCapacity());
        }

        // 4. 校验营业时间 (Opening hours respected)
        var requestTime = request.getDateTime().toLocalTime();
        var restaurant = table.getRestaurant();
        if (requestTime.isBefore(restaurant.getOpenTime()) || requestTime.isAfter(restaurant.getCloseTime())) {
            throw new BusinessException("Restaurant is closed at this time. Open: " + restaurant.getOpenTime() + " - " + restaurant.getCloseTime());
        }

        // 5. 校验是否有冲突 (No double-booking) - 使用时间段重叠检测
        // 假设标准用餐时间为 2 小时
        LocalDateTime requestStart = request.getDateTime();
        LocalDateTime searchStart = requestStart.minusHours(2); // 往前推2小时
        LocalDateTime searchEnd = requestStart.plusHours(2);    // 往后推2小时
        
        // 任何在这个 [searchStart, searchEnd] 区间内开始的预约，都会和当前请求冲突
        List<Reservation> conflicts = reservationRepository.findConflictingReservations(
            request.getTableId(),
            searchStart,
            searchEnd,
            ReservationStatus.CANCELLED // 已取消的预约不算冲突
        );

        if (!conflicts.isEmpty()) {
            throw new BusinessException("This table is already booked for the selected time slot (Overlap detected).");
        }

        // 6. 一切正常，保存预定！
        Reservation reservation = new Reservation();
        reservation.setCustomer(customer);
        reservation.setTable(table);
        reservation.setDateTime(request.getDateTime());
        reservation.setGuestCount(request.getGuestCount());
        reservation.setStatus(ReservationStatus.PENDING);

        return reservationRepository.save(reservation);
    }
}