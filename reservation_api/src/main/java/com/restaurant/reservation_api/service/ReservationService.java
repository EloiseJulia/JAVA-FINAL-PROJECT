package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.exception.BusinessException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.model.dto.ReservationRequestDTO;
import com.restaurant.reservation_api.model.entity.*;
import com.restaurant.reservation_api.model.enums.ReservationStatus;
import com.restaurant.reservation_api.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final CustomerRepository customerRepository;
    private final RestaurantRepository restaurantRepository;
    private final RestaurantTableRepository tableRepository;
    private static final int DEFAULT_DINING_DURATION_HOURS = 2; // 标准用餐时长
    private static final int SUGGESTION_INTERVAL_MINUTES = 30;  // 智能建议的时间间隔
    private static final int LAST_ORDER_BUFFER_HOURS = 2;       // 关门前多久停止接客

    // ==========================================
    // ✅ 2. 定义错误信息常量 (Magic Strings)
    // ==========================================
    private static final String MSG_CUSTOMER_NOT_FOUND = "Customer not found";
    private static final String MSG_RESTAURANT_NOT_FOUND = "Restaurant not found";
    private static final String MSG_CAPACITY_EXCEEDED = "No tables available for this guest count (Capacity exceeded).";
    private static final String MSG_NO_TABLES_FOUND = "No tables available for the selected time slot.";
    private static final String MSG_TRY_THESE_TIMES = " Try these available times: ";
    private static final String MSG_FULLY_BOOKED = " Fully booked for the day.";
    private static final String MSG_OUTSIDE_HOURS = "Reservation time is outside of opening hours (%s - %s)"; // 使用格式化占位符

    // 构造函数注入所有依赖
    public ReservationService(ReservationRepository reservationRepository,
                              CustomerRepository customerRepository,
                              RestaurantRepository restaurantRepository,
                              RestaurantTableRepository tableRepository) {
        this.reservationRepository = reservationRepository;
        this.customerRepository = customerRepository;
        this.restaurantRepository = restaurantRepository;
        this.tableRepository = tableRepository;
    }

@Transactional
    public Reservation createReservation(ReservationRequestDTO request) {
        // 1. 验证客户是否存在
        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException(MSG_CUSTOMER_NOT_FOUND));

        // 2. 验证餐厅是否存在
        Restaurant restaurant = restaurantRepository.findById(request.getRestaurantId())
                .orElseThrow(() -> new ResourceNotFoundException(MSG_RESTAURANT_NOT_FOUND));

        // 3. 验证营业时间
        LocalTime requestTime = request.getReservationTime().toLocalTime();
        if (requestTime.isBefore(restaurant.getOpenTime()) || requestTime.isAfter(restaurant.getCloseTime())) {
            throw new BusinessException(MSG_OUTSIDE_HOURS + 
                restaurant.getOpenTime() + " - " + restaurant.getCloseTime() + ")");
        }

        // 4. 获取所有容量足够的候选桌子
        List<RestaurantTable> candidates = tableRepository.findByRestaurantIdAndCapacityGreaterThanEqualOrderByCapacityAsc(
                restaurant.getId(), request.getGuestCount());

        if (candidates.isEmpty()) {
            throw new BusinessException(MSG_CAPACITY_EXCEEDED );
        }

        RestaurantTable selectedTable = null;
        
        // 假设每次预订占用 2 小时
        LocalDateTime startTime = request.getReservationTime();
        LocalDateTime endTime = startTime.plusHours(DEFAULT_DINING_DURATION_HOURS);

        // --- 核心逻辑：自动分配 (Best Fit 策略) ---
        // 遍历所有候选桌子，寻找“可用”且“容量最小”的那一张
        for (RestaurantTable table : candidates) {
            
            // 4.1 检查时间冲突
            List<Reservation> conflicts = reservationRepository.findConflictingReservations(table.getId(), startTime, endTime);
            
            // 如果该桌子在该时段没有冲突
            if (conflicts.isEmpty()) {
                
                // 4.2 择优录取：
                // 如果是第一张找到的可用桌子 (selectedTable == null)
                // 或者 当前桌子比之前找到的桌子更小 (更节省资源)
                if (selectedTable == null || table.getCapacity() < selectedTable.getCapacity()) {
                    selectedTable = table;
                }
            }
        }

        // --- 错误处理：如果没有找到桌子，提供智能建议 ---
        if (selectedTable == null) {
            // 调用辅助方法获取建议时间
            List<LocalTime> suggestions = findAvailableTimeSlots(
                    restaurant.getId(), 
                    request.getReservationTime().toLocalDate(), 
                    request.getGuestCount()
            );
            
            String message = MSG_NO_TABLES_FOUND;
            if (!suggestions.isEmpty()) {
                message += MSG_TRY_THESE_TIMES + suggestions.toString();
            } else {
                message += MSG_FULLY_BOOKED;
            }
            
            // 抛出异常 (对应 HTTP 409 Conflict)
            throw new BusinessException(message);
        }

        // 5. 保存预订
        Reservation reservation = new Reservation();
        reservation.setCustomer(customer);
        reservation.setTable(selectedTable);
        reservation.setReservationTime(request.getReservationTime());
        reservation.setGuestCount(request.getGuestCount());
        reservation.setStatus(ReservationStatus.PENDING);

        return reservationRepository.save(reservation);
    }

    /**
     * 辅助方法：寻找指定日期当天的所有可用时间段 (步进 30 分钟)
     */
    public List<LocalTime> findAvailableTimeSlots(Long restaurantId, LocalDate date, int guestCount) {
        List<LocalTime> availableSlots = new ArrayList<>();
        
        // 获取餐厅信息
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException(MSG_RESTAURANT_NOT_FOUND));

        // 找出该餐厅所有能容纳客人的桌子
        List<RestaurantTable> suitableTables = tableRepository.findByRestaurantIdAndCapacityGreaterThanEqualOrderByCapacityAsc(
                restaurantId, guestCount);

        if (suitableTables.isEmpty()) {
            return availableSlots;
        }

        // 扫描范围：从开门 到 关门前2小时
        LocalTime scanTime = restaurant.getOpenTime();
        LocalTime lastOrderTime = restaurant.getCloseTime().minusHours(LAST_ORDER_BUFFER_HOURS);

        while (!scanTime.isAfter(lastOrderTime)) {
            LocalDateTime currentStart = LocalDateTime.of(date, scanTime);
            LocalDateTime currentEnd = currentStart.plusHours(LAST_ORDER_BUFFER_HOURS);

            boolean isSlotAvailable = false;

            // 只要有一张桌子在这个时间点空闲，该时间点就有效
            for (RestaurantTable table : suitableTables) {
                List<Reservation> conflicts = reservationRepository.findConflictingReservations(table.getId(), currentStart, currentEnd);
                if (conflicts.isEmpty()) {
                    isSlotAvailable = true;
                    break; 
                }
            }

            if (isSlotAvailable) {
                availableSlots.add(scanTime);
            }

            // 步进 30 分钟
            scanTime = scanTime.plusMinutes(SUGGESTION_INTERVAL_MINUTES);
        }

        return availableSlots;
    }
    public Reservation getReservationById(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with id: " + id));
    }

    @Transactional
    public void cancelReservation(Long id) {
        Reservation reservation = getReservationById(id);
        
        // Business Rule: Cancellation rules
        if (reservation.getStatus() != ReservationStatus.PENDING && reservation.getStatus() != ReservationStatus.CONFIRMED) {
            throw new BusinessException("Only PENDING or CONFIRMED reservations can be cancelled.");
        }

        reservation.setStatus(ReservationStatus.CANCELLED);
        reservationRepository.save(reservation);
    }
    
    public List<Reservation> getCustomerReservations(Long customerId) {
        // 验证客户是否存在
        if (!customerRepository.existsById(customerId)) {
             throw new ResourceNotFoundException(MSG_CUSTOMER_NOT_FOUND);
        }
        return reservationRepository.findByCustomer_Id(customerId);
    }
    @Transactional
    public void completeReservation(Long id) {
        Reservation reservation = getReservationById(id);

        if (reservation.getStatus() == ReservationStatus.CANCELLED) {
            throw new BusinessException("Cannot complete a cancelled reservation.");
        }
        
        reservation.setStatus(ReservationStatus.COMPLETED);
        reservationRepository.save(reservation);
    }
    
    
}