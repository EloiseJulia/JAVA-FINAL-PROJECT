package com.restaurant.reservation.service;

import com.restaurant.reservation.dto.AvailabilityResponse;
import com.restaurant.reservation.dto.ReservationRequest;
import com.restaurant.reservation.dto.ReservationResponse;
import com.restaurant.reservation.dto.TimeSlotAvailability;
import com.restaurant.reservation.entity.Customer;
import com.restaurant.reservation.entity.Reservation;
import com.restaurant.reservation.entity.ReservationStatus;
import com.restaurant.reservation.entity.Restaurant;
import com.restaurant.reservation.entity.Table;
import com.restaurant.reservation.exception.ResourceConflictException;
import com.restaurant.reservation.exception.ResourceNotFoundException;
import com.restaurant.reservation.exception.ValidationException;
import com.restaurant.reservation.repository.CustomerRepository;
import com.restaurant.reservation.repository.ReservationRepository;
import com.restaurant.reservation.repository.TableRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final CustomerRepository customerRepository;
    private final TableRepository tableRepository;
    private final RestaurantService restaurantService;

    public ReservationService(
            ReservationRepository reservationRepository,
            CustomerRepository customerRepository,
            TableRepository tableRepository,
            RestaurantService restaurantService) {
        this.reservationRepository = reservationRepository;
        this.customerRepository = customerRepository;
        this.tableRepository = tableRepository;
        this.restaurantService = restaurantService;
    }

    // -----------------------------------------------------------------
    // 1. CREATE 预订
    // -----------------------------------------------------------------
    @Transactional
    public ReservationResponse createReservation(ReservationRequest request) {
        // 1. 查找和验证关联实体
        Customer customer = findCustomer(request.getCustomerId());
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
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with ID: " + reservationId));

        validateCancellation(reservation); // 包含重复取消的校验

        reservation.setStatus(ReservationStatus.CANCELLED);
        Reservation cancelledReservation = reservationRepository.save(reservation);

        return new ReservationResponse(cancelledReservation);
    }

    // -----------------------------------------------------------------
    // 2.5. 手动完成预订 (COMPLETE - Bonus 3 Prerequisite)
    // -----------------------------------------------------------------
    @Transactional
    public ReservationResponse completeReservation(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with ID: " + reservationId));

        // 验证状态：只有 PENDING 状态可以转换为 COMPLETED，且日期必须在过去
        validateCompletionStatus(reservation);

        reservation.setStatus(ReservationStatus.COMPLETED);
        Reservation completedReservation = reservationRepository.save(reservation);

        return new ReservationResponse(completedReservation);
    }

    // -----------------------------------------------------------------
    // 2.7. 部分更新预订 (UPDATE - 修复 405 编译错误) ⭐️ 新增方法
    // -----------------------------------------------------------------
    @Transactional
    public ReservationResponse updateReservation(Long id, ReservationRequest request) {
        // 1. 查找现有预订
        Reservation existingReservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with ID: " + id));

        // 2. 校验：不能修改已取消或已完成的预订
        if (existingReservation.getStatus() != ReservationStatus.PENDING) {
            throw new ResourceConflictException("Cannot modify a reservation that is not in PENDING status.");
        }

        // 3. 应用更新 (只更新 Request 中非空/非默认值字段)

        // 3.1 更新日期 (核心：用于 API 测试中将日期改为过去)
        if (request.getDate() != null && !request.getDate().equals(existingReservation.getReservationDate())) {
            existingReservation.setReservationDate(request.getDate());
        }

        // 3.2 更新时间
        if (request.getTime() != null && !request.getTime().equals(existingReservation.getReservationTime())) {
            // 重新检查营业时间
            validateOperatingHours(request, existingReservation.getTable().getRestaurant());
            existingReservation.setReservationTime(request.getTime());
        }

        // 3.3 更新人数
        if (request.getGuests() != 0 && request.getGuests() != existingReservation.getGuestCount()) {
            // 校验容量
            validateCapacity(request.getGuests(), existingReservation.getTable().getCapacity());
            existingReservation.setGuestCount(request.getGuests());
        }

        // 4. 保存并返回 DTO
        Reservation updatedReservation = reservationRepository.save(existingReservation);
        return new ReservationResponse(updatedReservation);
    }

    // -----------------------------------------------------------------
    // 3. 高级查询：检查可用性 (READ)
    // -----------------------------------------------------------------
    @Transactional(readOnly = true)
    public AvailabilityResponse checkAvailability(Long restaurantId, LocalDate date) {
        // 使用 restaurantService.getById() 来获取 Restaurant 实体
        Restaurant restaurant = restaurantService.getById(restaurantId);

        // 2. 查找该日期的所有非取消预订
        List<Reservation> bookedReservations = reservationRepository
                .findByTableRestaurantIdAndReservationDateAndStatusNot(
                        restaurantId,
                        date,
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
    // 4. 获取单个预订详情 (READ - By ID)
    // -----------------------------------------------------------------
    @Transactional(readOnly = true)
    public ReservationResponse getReservationById(Long reservationId) {
        // 查找预订实体。如果找不到，抛出 ResourceNotFoundException (映射到 404)
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with ID: " + reservationId));

        // 转换为 DTO 返回
        return new ReservationResponse(reservation);
    }

    // -----------------------------------------------------------------
    // 私有辅助方法：业务规则校验
    // -----------------------------------------------------------------

    /** 辅助方法 1: 检查所有规则 */
    private void validateReservationRules(ReservationRequest request, Table table) {
        // 业务规则 D: 检查日期是否在过去 (强制规则 #4)
        validateFutureDate(request.getDate()); // 抛出 ValidationException (400)

        // 业务规则 A: 检查桌位容量
        validateCapacity(request.getGuests(), table.getCapacity()); // 抛出 ValidationException (400)

        // 业务规则 B: 检查是否重复预订
        validateDoubleBooking(request, table.getId()); // 抛出 ResourceConflictException (409)

        // 业务规则 C: 检查营业时间
        validateOperatingHours(request, table.getRestaurant()); // 抛出 ValidationException (400)
    }

    /** 辅助方法 2: 验证容量 (业务规则 A) */
    private void validateCapacity(int guests, int capacity) {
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

        if (isBooked) {
            // 双重预订是业务冲突，返回 409 Conflict
            throw new ResourceConflictException("This table is already booked for this time slot.");
        }
    }

    /** 辅助方法 4: 验证营业时间 (业务规则 C) */
    private void validateOperatingHours(ReservationRequest request, Restaurant restaurant) {
        LocalTime reservationTime = request.getTime();
        LocalTime open = restaurant.getOpenTime();
        LocalTime close = restaurant.getCloseTime();

        // 校验逻辑：预订时间必须在 [openTime, closeTime) 之间
        if (reservationTime.isBefore(open) || !reservationTime.isBefore(close)) {
            throw new ValidationException(
                    String.format("Reservation time %s is outside restaurant hours (%s to %s).", reservationTime, open,
                            close));
        }
    }

    /** 辅助方法 4.5: 验证日期是否在未来 (业务规则 D) */
    private void validateFutureDate(LocalDate date) {
        if (date.isBefore(LocalDate.now())) {
            // ⭐️ 强制规则 #4 保持开启
            throw new ValidationException("Cannot make a reservation for a past date.");
        }
    }

    /** 辅助方法 5: 验证取消状态 (业务规则 E) */
    private void validateCancellation(Reservation reservation) {
        // 重复取消或状态无效的取消，属于业务冲突
        if (reservation.getStatus() == ReservationStatus.COMPLETED ||
                reservation.getStatus() == ReservationStatus.CANCELLED) {
            // 重复取消是业务冲突，返回 409 Conflict
            throw new ResourceConflictException(
                    String.format("Cannot transition from status %s. Reservation is already cancelled or completed.",
                            reservation.getStatus()));
        }
        // 业务规则：不能取消过去的预订 (属于输入/逻辑校验错误)
        if (reservation.getReservationDate().isBefore(LocalDate.now())) {
            throw new ValidationException("Cannot cancel a reservation that is in the past.");
        }
    }

    /** 辅助方法 5.5: 验证完成状态 (业务规则 E.5) */
    private void validateCompletionStatus(Reservation reservation) {
        // 只有 PENDING 状态可以转换为 COMPLETED。CANCELLED/COMPLETED 状态不能再次完成。
        if (reservation.getStatus() == ReservationStatus.CANCELLED ||
                reservation.getStatus() == ReservationStatus.COMPLETED) {

            // 抛出 409 Conflict，表示状态转换冲突
            throw new ResourceConflictException(
                    String.format("Reservation status is already %s and cannot be marked as COMPLETED.",
                            reservation.getStatus()));
        }

        // 增强校验：不能手动完成未来的预订（除非预订日期已过）
        // ⭐️ 这是我们为单元测试保留的健壮性校验。
        if (reservation.getReservationDate().isAfter(LocalDate.now())) {
            throw new ValidationException("Cannot manually complete a reservation that is in the future.");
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

    private Table findTable(Long tableId) {
        return tableRepository.findById(tableId)
                .orElseThrow(() -> new ResourceNotFoundException("Table not found with ID: " + tableId));
    }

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