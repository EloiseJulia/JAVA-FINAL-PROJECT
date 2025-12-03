// service/ReservationService.java
package com.restaurant.reservationapi.service;

import com.restaurant.reservationapi.dto.request.CreateReservationRequest;
import com.restaurant.reservationapi.dto.response.ReservationResponse;
import com.restaurant.reservationapi.dto.response.RestaurantResponse;
import com.restaurant.reservationapi.dto.response.CustomerResponse;
import com.restaurant.reservationapi.dto.response.TableResponse;
import com.restaurant.reservationapi.exception.ConflictException;
import com.restaurant.reservationapi.exception.ResourceNotFoundException;
import com.restaurant.reservationapi.exception.ValidationException;
import com.restaurant.reservationapi.model.*;
import com.restaurant.reservationapi.repository.CustomerRepository;
import com.restaurant.reservationapi.repository.ReservationRepository;
import com.restaurant.reservationapi.repository.TableRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;

@Service
@Transactional
public class ReservationService {

    private static final int RESERVATION_DURATION_HOURS = 2;

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private TableRepository tableRepository;

    public ReservationResponse createReservation(CreateReservationRequest request) {
        validateReservationRequest(request);

        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException("顾客不存在，ID: " + request.getCustomerId()));

        DiningTable table = tableRepository.findById(request.getTableId())
                .orElseThrow(() -> new ResourceNotFoundException("餐桌不存在，ID: " + request.getTableId()));

        validateBusinessRules(request, table);

        // 创建预订并设置结束时间
        Reservation reservation = new Reservation(
                request.getReservationTime(),
                request.getNumberOfGuests(),
                customer,
                table
        );
        reservation.setStatus(ReservationStatus.PENDING);

        Reservation savedReservation = reservationRepository.save(reservation);
        return convertToResponse(savedReservation);
    }

    private void validateReservationRequest(CreateReservationRequest request) {
        if (request.getReservationTime().isBefore(LocalDateTime.now())) {
            throw new ValidationException("不能预订过去的时间");
        }
    }

    private void validateBusinessRules(CreateReservationRequest request, DiningTable table) {
        // 检查容量
        if (request.getNumberOfGuests() > table.getCapacity()) {
            throw new ConflictException("用餐人数超过餐桌容量。餐桌容量: " + table.getCapacity());
        }

        // 检查营业时间
        Restaurant restaurant = table.getRestaurant();
        LocalTime reservationTime = request.getReservationTime().toLocalTime();
        LocalTime reservationEndTime = reservationTime.plusHours(RESERVATION_DURATION_HOURS);

        if (reservationTime.isBefore(restaurant.getOpeningTime()) ||
                reservationEndTime.isAfter(restaurant.getClosingTime())) {
            throw new ConflictException("预订时间不在餐厅营业时间内。营业时间: " +
                    restaurant.getOpeningTime() + " - " + restaurant.getClosingTime());
        }

        // 检查时间冲突
        LocalDateTime startTime = request.getReservationTime();
        LocalDateTime endTime = startTime.plusHours(RESERVATION_DURATION_HOURS);

        List<Reservation> conflicts = reservationRepository.findConflictingReservations(
                table.getId(), startTime, endTime,
                Arrays.asList(ReservationStatus.PENDING, ReservationStatus.CONFIRMED));

        if (!conflicts.isEmpty()) {
            throw new ConflictException("该时间段餐桌已被预订");
        }
    }

    public ReservationResponse cancelReservation(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("预订不存在，ID: " + reservationId));

        if (reservation.getStatus() == ReservationStatus.CANCELLED) {
            throw new ConflictException("预订已取消");
        }

        if (reservation.getStatus() == ReservationStatus.COMPLETED) {
            throw new ConflictException("已完成的预订不能取消");
        }

        reservation.setStatus(ReservationStatus.CANCELLED);
        Reservation updatedReservation = reservationRepository.save(reservation);
        return convertToResponse(updatedReservation);
    }

    public ReservationResponse getReservationById(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("预订不存在，ID: " + id));
        return convertToResponse(reservation);
    }

    public List<ReservationResponse> getAllReservations() {
        return reservationRepository.findAllOrderByReservationTimeDesc().stream()
                .map(this::convertToResponse)
                .toList();
    }

    public List<ReservationResponse> getTableReservations(Long tableId) {
        if (!tableRepository.existsById(tableId)) {
            throw new ResourceNotFoundException("餐桌不存在，ID: " + tableId);
        }

        return reservationRepository.findByTableIdOrderByReservationTimeDesc(tableId).stream()
                .map(this::convertToResponse)
                .toList();
    }

    public List<ReservationResponse> getCustomerReservations(Long customerId) {
        if (!customerRepository.existsById(customerId)) {
            throw new ResourceNotFoundException("顾客不存在，ID: " + customerId);
        }

        return reservationRepository.findByCustomerId(customerId).stream()
                .map(this::convertToResponse)
                .toList();
    }

    private ReservationResponse convertToResponse(Reservation reservation) {
        // 创建CustomerResponse
        Customer customer = reservation.getCustomer();
        CustomerResponse customerResponse = new CustomerResponse(
                customer.getId(),
                customer.getName(),
                customer.getEmail(),
                customer.getPhoneNumber()
        );

        // 创建RestaurantResponse
        Restaurant restaurant = reservation.getTable().getRestaurant();
        RestaurantResponse restaurantResponse = new RestaurantResponse(
                restaurant.getId(),
                restaurant.getName(),
                restaurant.getAddress(),
                restaurant.getPhoneNumber(),
                restaurant.getOpeningTime(),
                restaurant.getClosingTime()
        );

        // 创建TableResponse（只包含餐厅ID）
        DiningTable table = reservation.getTable();
        TableResponse tableResponse = new TableResponse(
                table.getId(),
                table.getTableNumber(),
                table.getCapacity(),
                restaurant.getId()
        );

        // 创建完整的ReservationResponse（包含结束时间）
        return new ReservationResponse(
                reservation.getId(),
                reservation.getReservationTime(),
                reservation.getEndTime(), // 新增结束时间
                reservation.getNumberOfGuests(),
                reservation.getStatus(),
                customerResponse,
                tableResponse,
                restaurantResponse
        );
    }

    public List<Reservation> findConflictingReservations(Long tableId, LocalDateTime startTime,
                                                         LocalDateTime endTime, List<ReservationStatus> statuses) {
        return reservationRepository.findConflictingReservations(tableId, startTime, endTime, statuses);
    }
}