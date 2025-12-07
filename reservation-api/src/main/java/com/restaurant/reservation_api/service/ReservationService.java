package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.constant.SystemDefaults;
import com.restaurant.reservation_api.dto.request.CreateReservationRequest;
import com.restaurant.reservation_api.dto.response.AvailabilityResponse;
import com.restaurant.reservation_api.dto.response.ReservationResponse;
import com.restaurant.reservation_api.exception.BadRequestException;
import com.restaurant.reservation_api.exception.ConflictException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.model.entity.*;
import com.restaurant.reservation_api.model.enums.ReservationStatus;
import com.restaurant.reservation_api.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final CustomerRepository customerRepository;
    private final RestaurantRepository restaurantRepository;
    private final DiningTableRepository diningTableRepository;

    // Constructor Injection
    public ReservationService(ReservationRepository reservationRepository,
            CustomerRepository customerRepository,
            RestaurantRepository restaurantRepository,
            DiningTableRepository diningTableRepository) {
        this.reservationRepository = reservationRepository;
        this.customerRepository = customerRepository;
        this.restaurantRepository = restaurantRepository;
        this.diningTableRepository = diningTableRepository;
    }

    @Transactional
    public ReservationResponse createReservation(CreateReservationRequest request) {
        // 1. Fetch related entities
        Customer customer = getCustomer(request.getCustomerId());
        Restaurant restaurant = getRestaurant(request.getRestaurantId());

        // 2. Validate business rules (Time & Operations)
        validateReservationTime(request.getTime(), restaurant);

        // 3. Find an available table (Core Logic)
        DiningTable table = findAvailableTable(restaurant.getId(), request);

        // 4. Save reservation
        // 使用我们之前定义的 "业务构造函数"，自动设置状态为 PENDING
        Reservation reservation = new Reservation(
                request.getDate(),
                request.getTime(),
                request.getPartySize(),
                customer,
                table);

        return mapToResponse(reservationRepository.save(reservation));
    }

    @Transactional
    public ReservationResponse cancelReservation(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));

        if (reservation.getStatus() != ReservationStatus.PENDING &&
                reservation.getStatus() != ReservationStatus.CONFIRMED) {
            throw new ConflictException("Cannot cancel a reservation that is already completed or cancelled");
        }

        reservation.setStatus(ReservationStatus.CANCELLED);
        Reservation savedReservation = reservationRepository.save(reservation);

        return mapToResponse(savedReservation);
    }

    public List<ReservationResponse> getCustomerHistory(Long customerId) {
        if (!customerRepository.existsById(customerId)) {
            throw new ResourceNotFoundException("Customer not found with id: " + customerId);
        }

        return reservationRepository.findByCustomerId(customerId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public ReservationResponse getReservationById(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));
        return mapToResponse(reservation);
    }

    // Private Helper Methods

    private Customer getCustomer(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
    }

    private Restaurant getRestaurant(Long id) {
        return restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));
    }

    // 核心算法：寻找可用桌子
    private DiningTable findAvailableTable(Long restaurantId, CreateReservationRequest request) {
        // Step 1: 找到所有容量足够的桌子
        List<DiningTable> suitableTables = diningTableRepository
                .findByRestaurantIdAndCapacityGreaterThanEqualOrderByCapacityAsc(restaurantId, request.getPartySize());

        if (suitableTables.isEmpty()) {
            throw new BadRequestException("No table found with sufficient capacity");
        }

        // Step 2: 遍历检查是否有空闲 (Check for Double Booking)
        return suitableTables.stream()
                .filter(table -> isTableAvailable(table, request.getDate(), request.getTime()))
                .findFirst() // 找到第一个可用的就返回
                .orElseThrow(() -> new ConflictException("No tables available for this time slot"));
    }

    // Reservation starttime and endtime are valid
    private void validateReservationTime(LocalTime time, Restaurant restaurant) {
        LocalTime openingTime = restaurant.getOpeningTime();
        LocalTime closingTime = restaurant.getClosingTime();

        // 1. 基础范围检查 (Before Open / After Close)
        if (time.isBefore(openingTime)) {
            throw new BadRequestException("Reservation time is before opening time (" + openingTime + ")");
        }

        LocalTime estimatedEndTime = time.plusHours(SystemDefaults.DEFAULT_SLOT_DURATION);
        if (estimatedEndTime.isAfter(closingTime)) {
            throw new BadRequestException("Reservation exceeds closing time. Last seating is at " +
                    closingTime.minusHours(SystemDefaults.DEFAULT_SLOT_DURATION));
        }

        // 2. 【核心新增】固定时间槽校验 (Fixed Slot Validation)
        // 计算从开门到现在经过了多少分钟
        long minutesSinceOpen = Duration.between(openingTime, time).toMinutes();
        long slotDurationMinutes = SystemDefaults.DEFAULT_SLOT_DURATION * 60;

        // 如果不能整除，说明没有落在刻度上
        // 例如：开门 12:00，间隔 120分钟。
        // 请求 13:00 -> 经过 60 分钟 -> 60 % 120 != 0 -> 报错
        // 请求 14:00 -> 经过 120 分钟 -> 120 % 120 == 0 -> 通过
        if (minutesSinceOpen % slotDurationMinutes != 0) {
            throw new BadRequestException("Reservations are only allowed every " +
                    SystemDefaults.DEFAULT_SLOT_DURATION + " hours starting from " + openingTime);
        }
    }

    // Time Overlap checking
    private boolean isTableAvailable(DiningTable table, LocalDate date, LocalTime time) {
        // 直接询问数据库：这张桌子，在这个日期和时间点，有没有未取消的订单？
        boolean isTaken = reservationRepository.existsByTableIdAndReservationDateAndReservationTimeAndStatusNot(
                table.getId(),
                date,
                time,
                ReservationStatus.CANCELLED // 排除已取消的
        );
        // 如果被占用(isTaken)，则不可用(!isTaken)
        return !isTaken;
    }

    public AvailabilityResponse checkAvailability(Long restaurantId, LocalDate date, Integer partySize) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));
        List<DiningTable> suitableTables = diningTableRepository
                .findByRestaurantIdAndCapacityGreaterThanEqualOrderByCapacityAsc(restaurantId, partySize);
        if (suitableTables.isEmpty()) {
            return new AvailabilityResponse(restaurantId, date, new ArrayList<>());
        }
        List<LocalTime> availableSlots = new ArrayList<>();
        LocalTime currentTime = restaurant.getOpeningTime();
        LocalTime lastSeatingTime = restaurant.getClosingTime().minusHours(SystemDefaults.DEFAULT_SLOT_DURATION);
        while (!currentTime.isAfter(lastSeatingTime)) {
            boolean isSlotAvailable = false;
            for (DiningTable suitableTable : suitableTables) {
                if (isTableAvailable(suitableTable, date, currentTime)) {
                    isSlotAvailable = true;
                    break;
                }
            }
            if (isSlotAvailable) {
                availableSlots.add(currentTime);
            }
            currentTime = currentTime.plusHours(SystemDefaults.DEFAULT_SLOT_DURATION);
        }
        return new AvailabilityResponse(restaurantId, date, availableSlots);
    }

    private ReservationResponse mapToResponse(Reservation reservation) {
        return new ReservationResponse(
                reservation.getId(),
                reservation.getReservationDate(),
                reservation.getReservationTime(),
                reservation.getPartySize(),
                reservation.getStatus(),
                reservation.getCustomer().getName(),
                reservation.getTable().getTableNumber());
    }
}