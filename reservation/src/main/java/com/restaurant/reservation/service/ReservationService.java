package com.restaurant.reservation.service;

import com.restaurant.reservation.dto.ReservationRequest;
import com.restaurant.reservation.dto.ReservationResponse;
import com.restaurant.reservation.entity.*;
import com.restaurant.reservation.exception.ResourceNotFoundException;
import com.restaurant.reservation.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;

@Service
public class ReservationService {

    // 依赖注入，只注入 Repository
    private final ReservationRepository reservationRepository;
    private final CustomerRepository customerRepository;
    private final RestaurantTableRepository tableRepository;

    // 构造器注入（手动）
    public ReservationService(
            ReservationRepository reservationRepository,
            CustomerRepository customerRepository,
            RestaurantTableRepository tableRepository) {
        this.reservationRepository = reservationRepository;
        this.customerRepository = customerRepository;
        this.tableRepository = tableRepository;
    }

    // -----------------------------------------------------------------
    // 1. CREATE 预订 (公开方法 - 简洁的调度中心)
    // -----------------------------------------------------------------
    @Transactional
    public ReservationResponse createReservation(ReservationRequest request) {
        // 1. 查找和验证关联实体
        Customer customer = findCustomer(request.getCustomerId());
        RestaurantTable table = findTable(request.getTableId());

        // 2. 核心业务规则校验 (所有复杂逻辑都隐藏在这个方法中)
        validateReservationRules(request, table);

        // 3. 转换并保存
        Reservation reservation = convertToEntity(request, customer, table);
        Reservation savedReservation = reservationRepository.save(reservation);

        // 4. 返回
        return new ReservationResponse(savedReservation);
    }

    // -----------------------------------------------------------------
    // 2. 取消预订 (CANCEL)
    // -----------------------------------------------------------------
    @Transactional
    public ReservationResponse cancelReservation(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", reservationId));

        validateCancellation(reservation); // 业务规则：检查状态和时间是否允许取消

        reservation.setStatus(ReservationStatus.CANCELLED);
        Reservation cancelledReservation = reservationRepository.save(reservation);

        return new ReservationResponse(cancelledReservation);
    }

    // -----------------------------------------------------------------
    // 辅助方法：业务规则校验 (复杂逻辑的实现，职责分离)
    // -----------------------------------------------------------------

    /** 辅助方法 1: 检查所有规则 (保持 createReservation 简洁) */
    private void validateReservationRules(ReservationRequest request, RestaurantTable table) {
        // 业务规则 A: 检查桌位容量
        validateCapacity(request.getGuests(), table.getCapacity());

        // 业务规则 B: 检查是否重复预订
        validateDoubleBooking(request, table.getId());

        // 业务规则 C: 检查营业时间
        validateOperatingHours(request, table.getRestaurant());
    }

    /** 辅助方法 2: 验证容量 (业务规则 A) */
    private void validateCapacity(int guests, int capacity) {
        if (guests > capacity) {
            throw new IllegalArgumentException(
                    String.format("Guest count (%d) exceeds table capacity (%d).", guests, capacity));
        }
    }

    /** 辅助方法 3: 验证重复预订 (业务规则 B) */
    private void validateDoubleBooking(ReservationRequest request, Long tableId) {
        boolean isBooked = reservationRepository.existsByTableIdAndReservationDateAndReservationTimeAndStatusNot(
                tableId,
                request.getDate(),
                request.getTime(),
                ReservationStatus.CANCELLED);

        if (isBooked) {
            throw new IllegalArgumentException("This table is already booked for this time slot.");
        }
    }

    /** 辅助方法 4: 验证营业时间 (业务规则 C) */
    private void validateOperatingHours(ReservationRequest request, Restaurant restaurant) {
        LocalTime reservationTime = request.getTime();
        LocalTime open = restaurant.getOpenTime();
        LocalTime close = restaurant.getCloseTime();

        // 检查预订时间是否在营业时间[open, close]之间
        if (reservationTime.isBefore(open) || reservationTime.isAfter(close)) {
            throw new IllegalArgumentException(
                    String.format("Reservation time %s is outside restaurant hours (%s to %s).", reservationTime, open,
                            close));
        }
    }

    /** 辅助方法 5: 验证取消状态 (业务规则 D) */
    private void validateCancellation(Reservation reservation) {
        if (reservation.getStatus() == ReservationStatus.COMPLETED ||
                reservation.getStatus() == ReservationStatus.CANCELLED) {
            throw new IllegalArgumentException(
                    String.format("Cannot cancel a reservation in %s status.", reservation.getStatus()));
        }
        // 业务规则：不能取消过去的预订
        if (reservation.getReservationDate().isBefore(java.time.LocalDate.now())) {
            throw new IllegalArgumentException("Cannot cancel a reservation that is in the past.");
        }
    }

    // -----------------------------------------------------------------
    // 辅助方法：Finders 和 Converters
    // -----------------------------------------------------------------

    private Customer findCustomer(Long customerId) {
        return customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", customerId));
    }

    private RestaurantTable findTable(Long tableId) {
        return tableRepository.findById(tableId)
                .orElseThrow(() -> new ResourceNotFoundException("RestaurantTable", tableId));
    }

    private Reservation convertToEntity(ReservationRequest request, Customer customer, RestaurantTable table) {
        Reservation reservation = new Reservation();
        reservation.setCustomer(customer);
        reservation.setTable(table);
        reservation.setReservationDate(request.getDate());
        reservation.setReservationTime(request.getTime());
        reservation.setGuestCount(request.getGuests());
        reservation.setStatus(ReservationStatus.PENDING);
        return reservation;
    }
}