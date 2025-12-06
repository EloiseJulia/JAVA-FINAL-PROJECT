package com.example.reservation_api.service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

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
    public ReservationResponse createReservation(CreateReservationRequest request) {
        
        // 1. 查找依赖实体并验证存在性
        Restaurant restaurant = restaurantRepository.findById(request.getRestaurantId())
                .orElseThrow(() -> new NoSuchElementException("Restaurant not found with ID: " + request.getRestaurantId()));

        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new NoSuchElementException("Customer not found with ID: " + request.getCustomerId()));
        
        // 2. 查找合适的桌子 (容量检查和优化)
        Table availableTable = findSuitableTable(restaurant.getId(), request.getNumberOfGuests(), request.getReservationTime());
        
        if (availableTable == null) {
            throw new IllegalStateException("No available table found for the requested time and capacity.");
        }
        
        // 3. 创建预订实体
        Reservation reservation = new Reservation();
        reservation.setCustomer(customer);
        reservation.setTable(availableTable);
        reservation.setReservationTime(request.getReservationTime());
        reservation.setNumberOfGuests(request.getNumberOfGuests());
        reservation.setStatus(ReservationStatus.CONFIRMED); 
        
        // 4. 保存预订
        Reservation savedReservation = reservationRepository.save(reservation);

        // 5. 返回 DTO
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

        // 2. 查询所有预订并映射为 DTO (使用 ReservationRepository.findAllByCustomerIdOrderByReservationTimeDesc)
        return reservationRepository.findAllByCustomerIdOrderByReservationTimeDesc(customerId).stream()
                .map(this::mapToReservationResponse)
                .collect(Collectors.toList());
    }

    // ===============================================
    // COMMIT 11 新增方法 2: 取消预订
    // ===============================================
    @Override
    public ReservationResponse cancelReservation(Long reservationId) {
        // 1. 查找预订
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new NoSuchElementException("Reservation not found with ID: " + reservationId));
        
        // 2. 检查当前状态 (业务规则：已取消/已完成的不能再取消)
        if (reservation.getStatus() == ReservationStatus.CANCELLED) {
            throw new IllegalStateException("Reservation is already cancelled.");
        }
        
        // 3. 更新状态
        reservation.setStatus(ReservationStatus.CANCELLED);
        
        // 4. 保存并返回 DTO
        Reservation updatedReservation = reservationRepository.save(reservation);
        return mapToReservationResponse(updatedReservation);
    }
    
    // ===============================================
    // 辅助方法：查找最合适的可用桌子 (Commit 9 核心逻辑)
    // ===============================================
    private Table findSuitableTable(Long restaurantId, Integer guests, LocalDateTime reservationStartTime) {
        
        LocalDateTime reservationEndTime = reservationStartTime.plusHours(RESERVATION_DURATION_HOURS);
        
        // 1. 获取所有满足容量要求的桌子
        List<Table> potentialTables = tableRepository.findAllByRestaurantId(restaurantId).stream()
                .filter(table -> table.getCapacity() >= guests)
                .toList();
        
        if (potentialTables.isEmpty()) {
            return null;
        }
        
        // 2. 筛选出没有时间冲突的桌子，并找到最优化资源（最小容量）的桌子
        Table bestTable = potentialTables.stream()
                .filter(table -> {
                    // 使用 Repository 中定义的冲突查询方法
                    List<Reservation> conflicts = reservationRepository.findConflictingReservations(
                            table.getId(),
                            reservationStartTime,
                            reservationEndTime
                    );
                    // 如果没有冲突，则该桌子可用
                    return conflicts.isEmpty();
                })
                // 找到满足容量要求中 capacity 最小的桌子（资源优化）
                .min(Comparator.comparing(Table::getCapacity)) 
                .orElse(null);
        
        return bestTable;
    }

    // 辅助方法：Entity -> Response DTO 转换
    private ReservationResponse mapToReservationResponse(Reservation reservation) {
        return ReservationResponse.builder()
                .id(reservation.getId())
                .reservationTime(reservation.getReservationTime())
                .numberOfGuests(reservation.getNumberOfGuests())
                .status(reservation.getStatus().toString())
                .customerId(reservation.getCustomer().getId())
                .tableId(reservation.getTable().getId())
                .restaurantId(reservation.getTable().getRestaurant().getId())
                .build();
    }
}