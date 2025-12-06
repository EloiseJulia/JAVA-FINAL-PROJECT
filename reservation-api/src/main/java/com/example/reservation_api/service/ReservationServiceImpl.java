package com.example.reservation_api.service;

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
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException; // 暂时使用标准异常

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

        // 1. 查找依赖实体并验证存在性 (这里我们先用标准的 NoSuchElementException, 后面统一用自定义异常处理)
        Restaurant restaurant = restaurantRepository.findById(request.getRestaurantId())
                .orElseThrow(() -> new NoSuchElementException("Restaurant not found with ID: " + request.getRestaurantId()));

        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new NoSuchElementException("Customer not found with ID: " + request.getCustomerId()));

        // 2. 查找合适的桌子 (容量检查和优化)
        Table availableTable = findSuitableTable(restaurant.getId(), request.getNumberOfGuests(), request.getReservationTime());

        if (availableTable == null) {
            // 后续我们会用自定义异常表示业务失败，例如 NoTableAvailableException
            throw new IllegalStateException("No available table found for the requested time and capacity.");
        }

        // 3. 创建预订实体
        Reservation reservation = new Reservation();
        reservation.setCustomer(customer);
        reservation.setTable(availableTable);
        reservation.setReservationTime(request.getReservationTime());
        reservation.setNumberOfGuests(request.getNumberOfGuests());
        reservation.setStatus(ReservationStatus.CONFIRMED); // 假设立即确认，或 PENDING

        // 4. 保存预订
        Reservation savedReservation = reservationRepository.save(reservation);

        // 5. 返回 DTO
        return mapToReservationResponse(savedReservation);
    }

    // ===============================================
    // 辅助方法：查找最合适的可用桌子
    // ===============================================
    private Table findSuitableTable(Long restaurantId, Integer guests, LocalDateTime reservationStartTime) {

        // 1. 预订结束时间 (2小时)
        LocalDateTime reservationEndTime = reservationStartTime.plusHours(RESERVATION_DURATION_HOURS);

        // 2. 获取该餐厅所有满足容量要求的桌子 (capacity >= guests)
        List<Table> potentialTables = tableRepository.findAllByRestaurantId(restaurantId).stream()
                .filter(table -> table.getCapacity() >= guests)
                .toList();

        if (potentialTables.isEmpty()) {
            return null; // 没有足够容量的桌子
        }

        // 3. 筛选出没有时间冲突的桌子，并找到最优化资源（最小容量）的桌子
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

    // ===============================================
    // 辅助方法：Entity -> Response DTO 转换
    // ===============================================
    private ReservationResponse mapToReservationResponse(Reservation reservation) {
        return ReservationResponse.builder()
                .id(reservation.getId())
                .reservationTime(reservation.getReservationTime())
                .numberOfGuests(reservation.getNumberOfGuests())
                .status(reservation.getStatus().toString())
                .customerId(reservation.getCustomer().getId())
                .tableId(reservation.getTable().getId())
                .restaurantId(reservation.getTable().getRestaurant().getId()) // 通过 Table 获取 Restaurant ID
                .build();
    }
}