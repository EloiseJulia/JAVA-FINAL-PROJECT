package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.ReservationRequest;
import com.restaurant.reservation_api.dto.ReservationResponse;
import com.restaurant.reservation_api.entity.*;
import com.restaurant.reservation_api.exception.*;
import com.restaurant.reservation_api.repository.*;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

// @Service: 告诉 Spring 这是一个“服务层”组件。
// Spring 会在启动时自动创建这个类的实例，并把它放入容器中管理。
@Service
public class ReservationService {

    // 常量：定义预订时长为 2 小时，避免在代码里写死 "2" (Magic Number)
    private static final int RESERVATION_DURATION_HOURS = 2;

    private final ReservationRepository reservationRepo;
    private final RestaurantRepository restaurantRepo;
    private final TableRepository tableRepo;
    private final CustomerRepository customerRepo;

    // --- 构造函数注入 (Constructor Injection) ---
    // Spring 推荐的方式。当 Spring 创建 Service 时，会自动把需要的 Repository 塞进来。
    public ReservationService(ReservationRepository reservationRepo,
            RestaurantRepository restaurantRepo,
            TableRepository tableRepo,
            CustomerRepository customerRepo) {
        this.reservationRepo = reservationRepo;
        this.restaurantRepo = restaurantRepo;
        this.tableRepo = tableRepo;
        this.customerRepo = customerRepo;
    }

    // --- 核心方法：创建预订 ---
    public ReservationResponse createReservation(ReservationRequest request) {
        // 1. 获取并验证实体存在性
        Restaurant restaurant = restaurantRepo.findById(request.getRestaurantId())
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));

        Customer customer = customerRepo.findById(request.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));

        // 2. 验证业务规则：时间是否合法
        validateReservationTime(restaurant, request.getDateTime());

        // 3. 寻找可用桌子 (核心难点)
        RestaurantTable table = findAvailableTable(restaurant, request.getDateTime(), request.getGuestCount());

        // 4. 保存预订
        Reservation savedReservation = saveNewReservation(customer, table, request.getDateTime(),
                request.getGuestCount());

        // 5. 转换为 DTO 返回
        return mapToResponse(savedReservation);
    }

    // --- 辅助方法 1: 验证时间 ---
    private void validateReservationTime(Restaurant restaurant, LocalDateTime dateTime) {
        LocalTime time = dateTime.toLocalTime();

        // 检查是否早于开门时间 或 晚于（关门时间 - 2小时）
        // 比如 22:00 关门，那么 20:00 以后就不能预订了，因为要吃2小时
        if (time.isBefore(restaurant.getOpenTime()) ||
                time.isAfter(restaurant.getCloseTime().minusHours(RESERVATION_DURATION_HOURS))) {
            throw new ConflictException("Restaurant is closed at this time");
        }
    }

    // --- 辅助方法 2: 寻找可用桌子 ---
    private RestaurantTable findAvailableTable(Restaurant restaurant, LocalDateTime dateTime, Integer guests) {
        // 步骤 A: 找出该餐厅所有容量足够的桌子
        List<RestaurantTable> candidates = tableRepo.findByRestaurantIdAndCapacityGreaterThanEqual(
                restaurant.getId(), guests);

        // 步骤 B: 遍历这些桌子，看看哪张在那个时间段是空的
        for (RestaurantTable table : candidates) {
            if (isTableFree(table, dateTime)) {
                return table; // 找到第一张空桌子就返回
            }
        }

        // 如果循环结束还没找到，说明满了
        throw new ConflictException("No tables available for this time and guest count");
    }

    // --- 辅助方法 3: 检查单张桌子是否空闲 ---
    private boolean isTableFree(RestaurantTable table, LocalDateTime start) {
        LocalDateTime end = start.plusHours(RESERVATION_DURATION_HOURS);

        // 调用我们在 Repository 里写的自定义 SQL 查询
        List<Reservation> conflicts = reservationRepo.findConflictingReservations(table.getId(), start, end);

        // 如果冲突列表是空的 (isEmpty)，说明桌子是自由的
        return conflicts.isEmpty();
    }

    // --- 辅助方法 4: 保存逻辑 ---
    private Reservation saveNewReservation(Customer customer, RestaurantTable table, LocalDateTime time,
            Integer guests) {
        Reservation reservation = new Reservation();
        reservation.setCustomer(customer);
        reservation.setTable(table);
        reservation.setReservationTime(time);
        reservation.setGuestCount(guests);
        reservation.setStatus(ReservationStatus.CONFIRMED);

        return reservationRepo.save(reservation);
    }

    // --- 辅助方法 5: 实体转 DTO ---
    private ReservationResponse mapToResponse(Reservation r) {
        return new ReservationResponse(
                r.getId(),
                r.getTable().getRestaurant().getName(),
                r.getCustomer().getFirstName() + " " + r.getCustomer().getLastName(),
                r.getTable().getTableNumber(),
                r.getReservationTime(),
                r.getGuestCount(),
                r.getStatus());
    }
}