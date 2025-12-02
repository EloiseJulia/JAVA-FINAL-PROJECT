package com.restaurant.service;

import com.restaurant.model.dto.request.CreateReservationRequest;
import com.restaurant.model.dto.request.UpdateReservationRequest;
import com.restaurant.model.dto.response.ReservationResponse;
import com.restaurant.model.entity.*;
import com.restaurant.repository.ReservationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final RestaurantService restaurantService;
    private final TableService tableService;
    private final CustomerService customerService;

    /**
     * 创建新预订
     */
    public ReservationResponse createReservation(CreateReservationRequest request) {
        log.info("Creating reservation for customer {} at restaurant {} on {} {}",
                request.getCustomerId(), request.getRestaurantId(),
                request.getReservationDate(), request.getReservationTime());

        // 验证餐厅、顾客、餐桌存在
        restaurantService.validateRestaurantExists(request.getRestaurantId());
        customerService.validateCustomerExists(request.getCustomerId());

        // 获取顾客和餐厅
        Customer customer = customerService.getCustomerEntity(request.getCustomerId());
        Restaurant restaurant = restaurantService.getRestaurantEntity(request.getRestaurantId());

        // 验证营业时间
        if (!restaurant.isOpenAt(request.getReservationTime())) {
            throw new RuntimeException("Restaurant is not open at " + request.getReservationTime());
        }

        // 验证不是过去时间
        if (isPastDateTime(request.getReservationDate(), request.getReservationTime())) {
            throw new RuntimeException("Cannot make reservation for past date/time");
        }

        // 查找可用餐桌
        RestaurantTable table = findAvailableTable(restaurant, request.getReservationDate(),
                request.getReservationTime(), request.getNumberOfGuests());

        // 验证餐桌容量
        tableService.validateTableCapacity(table, request.getNumberOfGuests());

        // 创建预订
        Reservation reservation = new Reservation();
        reservation.setReservationDate(request.getReservationDate());
        reservation.setReservationTime(request.getReservationTime());
        reservation.setNumberOfGuests(request.getNumberOfGuests());
        reservation.setCustomer(customer);
        reservation.setTable(table);
        reservation.setStatus(ReservationStatus.PENDING);

        Reservation savedReservation = reservationRepository.save(reservation);
        log.info("Reservation created successfully with id: {}", savedReservation.getId());

        return ReservationResponse.from(savedReservation);
    }

    /**
     * 根据ID获取预订
     */
    @Transactional(readOnly = true)
    public ReservationResponse getReservationById(Long id) {
        log.info("Fetching reservation by id: {}", id);
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Reservation not found with id: " + id));

        return ReservationResponse.from(reservation);
    }

    /**
     * 取消预订
     */
    public ReservationResponse cancelReservation(Long id) {
        log.info("Cancelling reservation with id: {}", id);
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Reservation not found with id: " + id));

        if (!reservation.canBeCancelled()) {
            throw new RuntimeException("Reservation cannot be cancelled in current status: " + reservation.getStatus());
        }

        reservation.cancel();
        Reservation cancelledReservation = reservationRepository.save(reservation);
        log.info("Reservation cancelled successfully with id: {}", id);

        return ReservationResponse.from(cancelledReservation);
    }

    /**
     * 确认预订
     */
    public ReservationResponse confirmReservation(Long id) {
        log.info("Confirming reservation with id: {}", id);
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Reservation not found with id: " + id));

        reservation.confirm();
        Reservation confirmedReservation = reservationRepository.save(reservation);
        log.info("Reservation confirmed successfully with id: {}", id);

        return ReservationResponse.from(confirmedReservation);
    }

    /**
     * 获取顾客的预订历史
     */
    @Transactional(readOnly = true)
    public List<ReservationResponse> getCustomerReservations(Long customerId) {
        log.info("Fetching reservations for customer id: {}", customerId);
        customerService.validateCustomerExists(customerId);

        return reservationRepository.findReservationHistoryByCustomerId(customerId).stream()
                .map(ReservationResponse::from)
                .collect(Collectors.toList());
    }

    /**
     * 获取餐厅在特定日期的所有预订
     */
    @Transactional(readOnly = true)
    public List<ReservationResponse> getRestaurantReservationsByDate(Long restaurantId, LocalDate date) {
        log.info("Fetching reservations for restaurant {} on date: {}", restaurantId, date);
        restaurantService.validateRestaurantExists(restaurantId);

        return reservationRepository.findActiveReservationsByRestaurantAndDate(restaurantId, date).stream()
                .map(ReservationResponse::from)
                .collect(Collectors.toList());
    }

    /**
     * 更新预订
     */
    public ReservationResponse updateReservation(Long id, UpdateReservationRequest request) {
        log.info("Updating reservation with id: {}", id);
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Reservation not found with id: " + id));

        if (!reservation.canBeCancelled()) {
            throw new RuntimeException("Cannot update reservation in current status: " + reservation.getStatus());
        }

        // 验证新时间
        if (isPastDateTime(request.getReservationDate(), request.getReservationTime())) {
            throw new RuntimeException("Cannot update reservation to past date/time");
        }

        // 检查时间冲突（排除自身）
        boolean hasConflict = reservationRepository.findConflictingReservations(
                reservation.getTable().getId(), request.getReservationDate(), request.getReservationTime())
                .stream()
                .anyMatch(r -> !r.getId().equals(id));

        if (hasConflict) {
            throw new RuntimeException("Time slot is already booked for this table");
        }

        // 验证餐桌容量
        tableService.validateTableCapacity(reservation.getTable(), request.getNumberOfGuests());

        // 更新预订
        reservation.setReservationDate(request.getReservationDate());
        reservation.setReservationTime(request.getReservationTime());
        reservation.setNumberOfGuests(request.getNumberOfGuests());

        Reservation updatedReservation = reservationRepository.save(reservation);
        log.info("Reservation updated successfully with id: {}", id);

        return ReservationResponse.from(updatedReservation);
    }

    /**
     * 查找可用餐桌
     */
    private RestaurantTable findAvailableTable(Restaurant restaurant, LocalDate date,
            LocalTime time, Integer numberOfGuests) {
        List<RestaurantTable> availableTables = tableService.findAvailableTables(restaurant.getId(), numberOfGuests)
                .stream()
                .map(response -> tableService.getTableEntity(response.getId()))
                .collect(Collectors.toList());

        for (RestaurantTable table : availableTables) {
            // 检查时间冲突
            boolean hasConflict = reservationRepository.existsConflictingReservation(
                    table.getId(), date, time);

            if (!hasConflict) {
                return table;
            }
        }

        throw new RuntimeException("No available tables found for the requested time slot");
    }

    /**
     * 检查是否为过去时间
     */
    private boolean isPastDateTime(LocalDate date, LocalTime time) {
        LocalDateTime reservationDateTime = LocalDateTime.of(date, time);
        return reservationDateTime.isBefore(LocalDateTime.now());
    }
}
