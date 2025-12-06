// src/main/java/com/example/reservation_api/service/ReservationServiceImpl.java

package com.example.reservation_api.service;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional; // <<< 确保导入 Transactional

import com.example.reservation_api.dto.request.CreateReservationRequest;
import com.example.reservation_api.dto.response.ReservationResponse;
import com.example.reservation_api.model.Customer;
import com.example.reservation_api.model.Reservation;
import com.example.reservation_api.model.Restaurant;
import com.example.reservation_api.model.Table;
import com.example.reservation_api.model.enums.ReservationStatus;
import com.example.reservation_api.repository.CustomerRepository;
import com.example.reservation_api.repository.ReservationRepository;
import com.example.reservation_api.repository.RestaurantRepository;
import com.example.reservation_api.repository.TableRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ReservationServiceImpl implements ReservationService {

    private static final int RESERVATION_DURATION_HOURS = 2;

    private final ReservationRepository reservationRepository;
    private final RestaurantRepository restaurantRepository;
    private final CustomerRepository customerRepository;
    private final TableRepository tableRepository;

    @Override
    @Transactional // <<< 写入操作必须添加事务注解
    public ReservationResponse createReservation(CreateReservationRequest request) {
        
        // 1. 查找依赖实体并验证存在性
        Restaurant restaurant = restaurantRepository.findById(request.getRestaurantId())
                .orElseThrow(() -> new NoSuchElementException("Restaurant not found with ID: " + request.getRestaurantId()));

        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new NoSuchElementException("Customer not found with ID: " + request.getCustomerId()));
        
        // 2. 核心校验 A: 检查营业时间
        checkRestaurantHours(restaurant, request.getReservationTime()); 
        
        // 3. 核心校验 B: 查找合适的桌子 (容量检查和可用性检查)
        Table availableTable = findSuitableTable(restaurant.getId(), request.getNumberOfGuests(), request.getReservationTime());
        
        if (availableTable == null) {
            throw new IllegalStateException("No available table found for the requested time and capacity.");
        }
        
        // 4. 创建预订实体
        Reservation reservation = new Reservation();
        reservation.setCustomer(customer);
        reservation.setTable(availableTable);
        reservation.setReservationTime(request.getReservationTime());
        reservation.setNumberOfGuests(request.getNumberOfGuests());
        reservation.setStatus(ReservationStatus.CONFIRMED); 
        
        // 5. 保存预订
        Reservation savedReservation = reservationRepository.save(reservation);

        // 6. 返回 DTO
        return mapToReservationResponse(savedReservation);
    }

    // ===============================================
    // COMMIT 11 新增方法 1: 查询客户所有预订
    // ===============================================
    @Override
    public List<ReservationResponse> getCustomerReservations(Long customerId) {
        // 1. 验证客户是否存在 
        if (!customerRepository.existsById(customerId)) {
            throw new NoSuchElementException("Customer not found with ID: " + customerId);
        }

        // 2. 查询所有预订并映射为 DTO (需要 ReservationRepository 中定义该方法)
        return reservationRepository.findAllByCustomerIdOrderByReservationTimeDesc(customerId).stream()
                .map(this::mapToReservationResponse)
                .collect(Collectors.toList());
    }

    // ===============================================
    // COMMIT 11 新增方法 2: 取消预订
    // ===============================================
    @Override
    @Transactional
    public ReservationResponse cancelReservation(Long reservationId) {
        // 1. 查找预订
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new NoSuchElementException("Reservation not found with ID: " + reservationId));
        
        // 2. 检查当前状态 (业务规则：已取消/已完成的不能再取消)
        if (reservation.getStatus() == ReservationStatus.CANCELLED || reservation.getStatus() == ReservationStatus.COMPLETED) {
            throw new IllegalStateException("Reservation cannot be cancelled in its current state (" + reservation.getStatus() + ").");
        }
        
        // 3. 更新状态
        reservation.setStatus(ReservationStatus.CANCELLED);
        
        // 4. 保存并返回 DTO
        Reservation updatedReservation = reservationRepository.save(reservation);
        return mapToReservationResponse(updatedReservation);
    }
    
    // ===============================================
    // 辅助方法 1: 检查营业时间 (Commit 9 核心逻辑 A)
    // ===============================================
    private void checkRestaurantHours(Restaurant restaurant, LocalDateTime reservationTime) {
        LocalTime requestedTime = reservationTime.toLocalTime();
        LocalTime requestedEndTime = requestedTime.plusHours(RESERVATION_DURATION_HOURS);
        
        LocalTime openingTime = restaurant.getOpeningTime();
        LocalTime closingTime = restaurant.getClosingTime();
        
        // 检查预订开始时间是否在营业时间内
        if (requestedTime.isBefore(openingTime) || requestedTime.isAfter(closingTime)) {
            throw new IllegalStateException("Reservation time is outside restaurant opening hours (" + openingTime + " - " + closingTime + ")");
        }
        
        // 检查预订结束时间是否在营业时间内 (假设 closingTime 是可以接受预订结束的边界)
        if (requestedEndTime.isAfter(closingTime.plusMinutes(1))) { // 略微放宽边界，如果恰好是关门时间
            throw new IllegalStateException("Reservation duration extends beyond closing time (" + closingTime + ")");
        }
    }

    // ===============================================
    // 辅助方法 2: 查找最合适的可用桌子 (Commit 9 核心逻辑 B)
    // ===============================================
    private Table findSuitableTable(Long restaurantId, Integer guests, LocalDateTime reservationStartTime) {
        
        LocalDateTime reservationEndTime = reservationStartTime.plusHours(RESERVATION_DURATION_HOURS);
        
        // 1. 获取所有满足容量要求的桌子 (需要 TableRepository.findAllByRestaurantId 方法)
        List<Table> potentialTables = tableRepository.findAllByRestaurantId(restaurantId).stream()
                .filter(table -> table.getCapacity() >= guests)
                .toList();
        
        if (potentialTables.isEmpty()) {
            return null; // 稍后会被 createReservation 抛出 IllegalStateException
        }
        
        // 2. 筛选出没有时间冲突的桌子，并找到最优化资源（最小容量）的桌子
        Table bestTable = potentialTables.stream()
                .filter(table -> {
                    // 使用 Repository 中定义的冲突查询方法
                    // 修复：使用 findConflictingReservation (单数)
                    // 修复：因为 Repository 方法返回的是 Optional，这里应该用 isPresent()
                    return reservationRepository.findConflictingReservation(
                            table.getId(),
                            reservationStartTime,
                            reservationEndTime
                    ).isEmpty();
                })
                // 找到满足容量要求中 capacity 最小的桌子（资源优化）
                .min(Comparator.comparing(Table::getCapacity)) 
                .orElse(null);
        
        return bestTable;
    }

    // 辅助方法：Entity -> Response DTO 转换 (改为 private)
    private ReservationResponse mapToReservationResponse(Reservation reservation) {
        // 确保 Table 和 Restaurant 已经被加载 (由于 Lazy loading，需要访问它们)
        Restaurant restaurant = reservation.getTable().getRestaurant();

        return ReservationResponse.builder()
                .id(reservation.getId())
                .reservationTime(reservation.getReservationTime())
                .numberOfGuests(reservation.getNumberOfGuests())
                .status(reservation.getStatus().toString())
                .customerId(reservation.getCustomer().getId())
                .tableId(reservation.getTable().getId())
                // 确保 ReservationResponse 中有 restaurantId 字段
                .restaurantId(restaurant.getId()) 
                .restaurantName(restaurant.getName()) // 假设 Response DTO 中有这个字段
                .build();
    }
}