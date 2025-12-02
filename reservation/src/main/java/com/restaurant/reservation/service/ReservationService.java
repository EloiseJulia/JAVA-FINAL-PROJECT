package com.restaurant.reservation.service;

import com.restaurant.reservation.dto.AvailabilityResponse;
import com.restaurant.reservation.dto.ReservationRequest;
import com.restaurant.reservation.dto.ReservationResponse;
import com.restaurant.reservation.dto.TimeSlotAvailability; // 确保已在DTO包下独立定义
import com.restaurant.reservation.entity.*;
import com.restaurant.reservation.exception.ResourceNotFoundException;
import com.restaurant.reservation.exception.ValidationException; // 引入我们之前创建的ValidationException
import com.restaurant.reservation.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true) // 默认设为只读，只在需要写操作的方法上加 @Transactional
public class ReservationService {

    // 修正 1/5：将 RestaurantTableRepository 替换为 TableRepository
    private final ReservationRepository reservationRepository;
    private final CustomerRepository customerRepository;
    private final TableRepository tableRepository;
    private final RestaurantRepository restaurantRepository;

    // 修正 2/5：构造器注入的依赖名称
    public ReservationService(
            ReservationRepository reservationRepository,
            CustomerRepository customerRepository,
            TableRepository tableRepository,
            RestaurantRepository restaurantRepository) {
        this.reservationRepository = reservationRepository;
        this.customerRepository = customerRepository;
        this.tableRepository = tableRepository; // 修正依赖
        this.restaurantRepository = restaurantRepository;
    }

    // -----------------------------------------------------------------
    // 1. CREATE 预订 (公开方法 - 简洁的调度中心)
    // -----------------------------------------------------------------
    @Transactional
    public ReservationResponse createReservation(ReservationRequest request) {
        // 1. 查找和验证关联实体
        Customer customer = findCustomer(request.getCustomerId());

        // 修正 3/5：将 RestaurantTable 替换为 Table
        Table table = findTable(request.getTableId());

        // 2. 核心业务规则校验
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
        // 修正 ResourceNotFoundException 的构造器调用
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with ID: " + reservationId)); // 统一使用一个
                                                                                                                      // String
                                                                                                                      // 参数的构造器

        validateCancellation(reservation); // 业务规则：检查状态和时间是否允许取消

        reservation.setStatus(ReservationStatus.CANCELLED);
        Reservation cancelledReservation = reservationRepository.save(reservation);

        return new ReservationResponse(cancelledReservation);
    }

    // -----------------------------------------------------------------
    // 3. 高级查询：检查可用性 (READ)
    // -----------------------------------------------------------------
    @Transactional(readOnly = true)
    public AvailabilityResponse checkAvailability(Long restaurantId, LocalDate date) {
        // 修正 ResourceNotFoundException 的构造器调用
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with ID: " + restaurantId));

        // 2. 查找该日期的所有非取消预订
        // 注意: findByReservationDateAndTableRestaurantIdAndStatusNot 依赖于 JpaRepository
        // 规范
        List<Reservation> bookedReservations = reservationRepository
                .findByReservationDateAndTableRestaurantIdAndStatusNot(
                        date,
                        restaurantId,
                        ReservationStatus.CANCELLED);

        // 3. 计算可用性 (复杂逻辑，抽取为辅助方法)
        List<TimeSlotAvailability> slots = calculateAvailableSlots(restaurant, bookedReservations);

        // 4. 构建 Response
        AvailabilityResponse response = new AvailabilityResponse();
        response.setRestaurantName(restaurant.getName());
        response.setDate(date);
        response.setAvailableSlots(slots);
        return response;
    }

    // -----------------------------------------------------------------
    // 私有辅助方法：业务规则校验 (Clean Code 核心)
    // -----------------------------------------------------------------

    /** 辅助方法 1: 检查所有规则 */
    // 修正 4/5：将 RestaurantTable 替换为 Table
    private void validateReservationRules(ReservationRequest request, Table table) {
        // 业务规则 A: 检查桌位容量
        validateCapacity(request.getGuests(), table.getCapacity());

        // 业务规则 B: 检查是否重复预订
        validateDoubleBooking(request, table.getId());

        // 业务规则 C: 检查营业时间
        validateOperatingHours(request, table.getRestaurant());
    }

    // ... (其他 validate 方法，保持不变，但使用 ValidationException 更专业)

    /** 辅助方法 2: 验证容量 (业务规则 A) */
    private void validateCapacity(int guests, int capacity) {
        // 修正：使用更专业的 ValidationException
        if (guests > capacity) {
            throw new ValidationException(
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

        // 修正：使用更专业的 ValidationException
        if (isBooked) {
            throw new ValidationException("This table is already booked for this time slot.");
        }
    }

    /** 辅助方法 4: 验证营业时间 (业务规则 C) */
    private void validateOperatingHours(ReservationRequest request, Restaurant restaurant) {
        LocalTime reservationTime = request.getTime();
        LocalTime open = restaurant.getOpenTime();
        LocalTime close = restaurant.getCloseTime();

        // 检查预订时间是否在营业时间[open, close]之间
        // 修正：使用更专业的 ValidationException
        if (reservationTime.isBefore(open) || reservationTime.isAfter(close)) {
            throw new ValidationException(
                    String.format("Reservation time %s is outside restaurant hours (%s to %s).", reservationTime, open,
                            close));
        }
    }

    /** 辅助方法 5: 验证取消状态 (业务规则 D) */
    private void validateCancellation(Reservation reservation) {
        // 修正：使用更专业的 ValidationException
        if (reservation.getStatus() == ReservationStatus.COMPLETED ||
                reservation.getStatus() == ReservationStatus.CANCELLED) {
            throw new ValidationException(
                    String.format("Cannot cancel a reservation in %s status.", reservation.getStatus()));
        }
        // 业务规则：不能取消过去的预订
        // 修正：使用更专业的 ValidationException
        if (reservation.getReservationDate().isBefore(LocalDate.now())) {
            throw new ValidationException("Cannot cancel a reservation that is in the past.");
        }
    }

    // -----------------------------------------------------------------
    // 私有辅助方法：可用性计算
    // -----------------------------------------------------------------

    /** 辅助方法 6: 计算可用的时间段和桌位数 */
    private List<TimeSlotAvailability> calculateAvailableSlots(
            Restaurant restaurant,
            List<Reservation> bookedReservations) {
        List<TimeSlotAvailability> availableSlots = new java.util.ArrayList<>();
        LocalTime open = restaurant.getOpenTime();
        LocalTime close = restaurant.getCloseTime();
        // 假设预订间隔为 60 分钟 (1小时)
        int reservationIntervalMinutes = 60;

        // 遍历所有可能的预订时间点
        LocalTime currentTime = open;
        while (currentTime.isBefore(close)) {
            // 确保 restaurant.getTables() 返回的是 List<Table>
            int totalTables = restaurant.getTables().size();
            int bookedTables = countBookedTables(bookedReservations, currentTime);
            int available = totalTables - bookedTables;

            availableSlots.add(new TimeSlotAvailability(currentTime, totalTables, available));

            currentTime = currentTime.plusMinutes(reservationIntervalMinutes);
        }

        return availableSlots;
    }

    /** 辅助方法 7: 计算某个时间点已预订的桌子数量 (简单实现) */
    private int countBookedTables(List<Reservation> bookedReservations, LocalTime slotTime) {
        // 只检查预订时间完全匹配 slotTime 的预订
        return (int) bookedReservations.stream()
                .filter(r -> r.getReservationTime().equals(slotTime))
                .count();
    }

    // -----------------------------------------------------------------
    // 私有辅助方法：Finders 和 Converters
    // -----------------------------------------------------------------

    private Customer findCustomer(Long customerId) {
        return customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + customerId));
    }

    // 修正 5/5：将 RestaurantTable 替换为 Table
    private Table findTable(Long tableId) {
        return tableRepository.findById(tableId)
                .orElseThrow(() -> new ResourceNotFoundException("Table not found with ID: " + tableId));
    }

    // 修正 5/5：将 RestaurantTable 替换为 Table
    private Reservation convertToEntity(ReservationRequest request, Customer customer, Table table) {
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