package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.CreateReservationRequest;
import com.restaurant.reservation_api.dto.response.ReservationResponse;
import com.restaurant.reservation_api.exception.ConflictException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.model.*;
import com.restaurant.reservation_api.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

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
        // Bean Validation 已在 Controller 层处理，这里只处理业务验证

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

    private RestaurantTable getTableById(Long tableId) {
        RestaurantTable table = tableRepository.findById(tableId)
                .orElseThrow(() -> new ResourceNotFoundException("Table not found with id: " + tableId));

        // 确保餐厅关系已加载
        if (table.getRestaurant() == null) {
            throw new IllegalStateException("Table " + tableId + " has no restaurant assigned");
        }

        return table;
    }

    private Customer getCustomerById(Long customerId) {
        return customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + customerId));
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
            throw new ConflictException("Reservation must be within restaurant opening hours (" +
                    open + " - " + close + ")");
        }

        if (req.guestCount() > table.getCapacity()) {
            throw new ConflictException("Guest count (" + req.guestCount() +
                    ") exceeds table capacity (" + table.getCapacity() + ")");
        }

        boolean hasConflict = reservationRepository.existsByTableAndDateAndTimeOverlap(
                table, req.date(), req.startTime(), endTime);

        if (hasConflict) {
            throw new ConflictException("This table is already booked for the selected time slot");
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

        // 获取关联实体
        RestaurantTable table = reservation.getTable();
        Customer customer = reservation.getCustomer();

        // 验证关联实体是否存在
        if (table == null) {
            throw new ResourceNotFoundException("Table not found for reservation: " + id);
        }
        if (customer == null) {
            throw new ResourceNotFoundException("Customer not found for reservation: " + id);
        }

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
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with id: " + id));
    }

    public void cancelReservation(Long id) {
        Reservation reservation = getReservationEntityById(id);

        validateReservationCancellation(reservation);
        reservation.setStatus(ReservationStatus.CANCELLED);

        // 保存更改
        reservationRepository.save(reservation);
    }

    private void validateReservationCancellation(Reservation reservation) {
        if (reservation.getStatus() == ReservationStatus.CANCELLED) {
            throw new ConflictException("Reservation is already cancelled");
        }

        if (reservation.getStatus() == ReservationStatus.COMPLETED) {
            throw new ConflictException("Cannot cancel a completed reservation");
        }
    }

    // 新增：根据条件查询预订
    @Transactional(readOnly = true)
    public List<ReservationResponse> getReservationsByCriteria(ReservationStatus status, LocalDate date) {
        List<Reservation> reservations;

        if (status != null && date != null) {
            reservations = reservationRepository.findByStatusAndDate(status, date);
        } else if (status != null) {
            reservations = reservationRepository.findByStatus(status);
        } else if (date != null) {
            reservations = reservationRepository.findByDate(date);
        } else {
            reservations = reservationRepository.findAll();
        }

        return reservations.stream()
                .map(r -> {
                    RestaurantTable table = r.getTable();
                    Customer customer = r.getCustomer();

                    if (table == null || customer == null) {
                        // 跳过无效的预订记录
                        return null;
                    }

                    return new ReservationResponse(
                            r.getId(),
                            r.getDate(),
                            r.getStartTime(),
                            r.getEndTime(),
                            r.getGuestCount(),
                            r.getStatus(),
                            table.getId(),
                            table.getTableNumber(),
                            table.getCapacity(),
                            customer.getId(),
                            customer.getName(),
                            customer.getPhone());
                })
                .filter(r -> r != null)
                .collect(Collectors.toList());
    }

    // 新增：获取当前活跃的预订（非取消状态）
    @Transactional(readOnly = true)
    public List<ReservationResponse> getActiveReservations() {
        List<ReservationResponse> allReservations = getReservationsByCriteria(null, null);
        return allReservations.stream()
                .filter(r -> r.status() != ReservationStatus.CANCELLED)
                .collect(Collectors.toList());
    }

    // 加分项：确认预订（状态流转）
    public ReservationResponse confirmReservation(Long id) {
        Reservation reservation = getReservationEntityById(id);

        // 允许从PENDING状态确认，或者已经是CONFIRMED状态则直接返回
        if (reservation.getStatus() == ReservationStatus.CONFIRMED) {
            return getReservationById(id);
        }

        if (reservation.getStatus() != ReservationStatus.PENDING) {
            throw new ConflictException("Only PENDING reservations can be confirmed. Current status: " +
                    reservation.getStatus());
        }

        reservation.setStatus(ReservationStatus.CONFIRMED);
        reservationRepository.save(reservation);

        return getReservationById(id);
    }

    // 加分项：完成预订（状态流转）
    public ReservationResponse completeReservation(Long id) {
        Reservation reservation = getReservationEntityById(id);

        if (reservation.getStatus() != ReservationStatus.CONFIRMED) {
            throw new ConflictException("Only CONFIRMED reservations can be completed. Current status: " +
                    reservation.getStatus());
        }

        reservation.setStatus(ReservationStatus.COMPLETED);
        reservationRepository.save(reservation);

        return getReservationById(id);
    }
}