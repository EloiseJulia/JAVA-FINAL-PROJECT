package com.restaurant.restaurant_api.service;

import com.restaurant.restaurant_api.exception.ConflictException;
import com.restaurant.restaurant_api.exception.NotFoundException;
import com.restaurant.restaurant_api.model.*;
import com.restaurant.restaurant_api.repository.CustomerRepository;
import com.restaurant.restaurant_api.repository.ReservationRepository;
import com.restaurant.restaurant_api.repository.TableRepository;
import com.restaurant.restaurant_api.repository.RestaurantRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class ReservationService {

    private static final long RESERVATION_DURATION_MINUTES = 120; // 2 hours

    private final ReservationRepository reservationRepository;
    private final TableRepository tableRepository;
    private final CustomerRepository customerRepository;
    private final RestaurantRepository restaurantRepository;

    public ReservationService(ReservationRepository reservationRepository,
                              TableRepository tableRepository,
                              CustomerRepository customerRepository,
                              RestaurantRepository restaurantRepository) {
        this.reservationRepository = reservationRepository;
        this.tableRepository = tableRepository;
        this.customerRepository = customerRepository;
        this.restaurantRepository = restaurantRepository;
    }

    /**
     * 创建预订：检查顾客、桌子存在性；时间不在过去；在营业时间内；容量足够；无时间冲突
     */
    public Reservation createReservation(Long customerId, Long tableId, LocalDateTime reservationTime, int numberOfGuests) {
        if (reservationTime == null) {
            throw new IllegalArgumentException("reservationTime is required");
        }

        if (numberOfGuests <= 0) {
            throw new IllegalArgumentException("numberOfGuests must be positive");
        }

        // 顾客、桌子存在性
        var customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new NotFoundException("Customer not found: " + customerId));
        var table = tableRepository.findById(tableId)
                .orElseThrow(() -> new NotFoundException("Table not found: " + tableId));

        // 不能为过去时间（必须严格在现在之后）
        LocalDateTime now = LocalDateTime.now();
        if (!reservationTime.isAfter(now)) {
            throw new ConflictException("Cannot create reservation in the past or at current time");
        }

        // 容量检查
        if (numberOfGuests > table.getCapacity()) {
            throw new ConflictException("Number of guests exceeds table capacity: " + table.getCapacity());
        }

        // 营业时间检查：确保完整的时段在营业时间内
        var restaurant = table.getRestaurant();
        if (restaurant == null) {
            // 如果 table 实体的 restaurant 未被加载，尝试通过 repository 查
            restaurant = restaurantRepository.findById(table.getRestaurant().getId())
                    .orElseThrow(() -> new NotFoundException("Restaurant not found for table: " + tableId));
        }
        LocalTime opening = restaurant.getOpeningTime();
        LocalTime closing = restaurant.getClosingTime();

        LocalTime startLocal = reservationTime.toLocalTime();
        LocalTime endLocal = reservationTime.plusMinutes(RESERVATION_DURATION_MINUTES).toLocalTime();

        // 判断是否跨午夜
        boolean crossesMidnight = closing.isBefore(opening);

        boolean withinHours;
        if (crossesMidnight) {
        // 跨午夜：只要 start 或 end 在开业时段内即可
            withinHours = !startLocal.isBefore(opening) || !endLocal.isAfter(closing);
        } else {
        // 非跨午夜：简单比较
            withinHours = !startLocal.isBefore(opening) && !endLocal.isAfter(closing);
        }

        if (!withinHours) {
            throw new ConflictException("Reservation time must be within restaurant opening hours: " +
            opening + " - " + closing);
        }

        // 检查同桌在相近时间段的冲突：因为实体只存 reservationTime（无 end），我们取范围查询再在 Java 里判断重叠
        LocalDateTime windowStart = reservationTime.minusMinutes(RESERVATION_DURATION_MINUTES);
        LocalDateTime windowEnd = reservationTime.plusMinutes(RESERVATION_DURATION_MINUTES);

        List<Reservation> nearby = reservationRepository.findByTableIdAndReservationTimeBetween(tableId, windowStart, windowEnd);

        // 判定重叠： existingStart < newEnd && newStart < existingEnd
        long newStartEpoch = reservationTime.atZone(java.time.ZoneId.systemDefault()).toEpochSecond();
        long newEndEpoch = reservationTime.plusMinutes(RESERVATION_DURATION_MINUTES)
                .atZone(java.time.ZoneId.systemDefault()).toEpochSecond();

        boolean conflict = nearby.stream().anyMatch(existing -> {
            LocalDateTime existingStart = existing.getReservationTime();
            LocalDateTime existingEnd = existingStart.plusMinutes(RESERVATION_DURATION_MINUTES);
            long existStartEpoch = existingStart.atZone(java.time.ZoneId.systemDefault()).toEpochSecond();
            long existEndEpoch = existingEnd.atZone(java.time.ZoneId.systemDefault()).toEpochSecond();
            return existStartEpoch < newEndEpoch && newStartEpoch < existEndEpoch
                    && existing.getStatus() != ReservationStatus.CANCELLED;
        });

        if (conflict) {
            throw new ConflictException("Table is already booked for the requested time");
        }

        // 一切通过，创建预订，状态默认 PENDING
        Reservation reservation = new Reservation();
        reservation.setCustomer(customer);
        reservation.setTable(table);
        reservation.setReservationTime(reservationTime);
        reservation.setNumberOfGuests(numberOfGuests);
        reservation.setStatus(ReservationStatus.PENDING);

        return reservationRepository.save(reservation);
    }

    @Transactional(readOnly = true)
    public Reservation findById(Long reservationId) {
        return reservationRepository.findById(reservationId)
                .orElseThrow(() -> new NotFoundException("Reservation not found: " + reservationId));
    }

    /**
     * 取消预订：仅允许 PENDING 或 CONFIRMED 被取消
     * 如果调用者需要校验顾客权限，可以从 Controller 中先确认当前用户或传入 customerId 进行检查
     */
    public Reservation cancelReservation(Long reservationId) {
        Reservation r = findById(reservationId);

        if (r.getStatus() == ReservationStatus.CANCELLED) {
            return r; // already cancelled, idempotent
        }

        if (r.getStatus() != ReservationStatus.PENDING && r.getStatus() != ReservationStatus.CONFIRMED) {
            throw new ConflictException("Only PENDING or CONFIRMED reservations can be cancelled");
        }

        r.setStatus(ReservationStatus.CANCELLED);
        return reservationRepository.save(r);
    }

    /**
     * 获取客户的预订历史（可选：只查未来或过去）
     */
    @Transactional(readOnly = true)
    public List<Reservation> findByCustomer(Long customerId) {
        if (!customerRepository.existsById(customerId)) {
            throw new NotFoundException("Customer not found: " + customerId);
        }
        return reservationRepository.findByCustomerId(customerId);
    }

    /**
     * 变更预订状态（示例方法，控制状态流）
     */
    public Reservation changeStatus(Long reservationId, ReservationStatus newStatus) {
        Reservation r = findById(reservationId);

        // 允许的流（简化示例）：PENDING -> CONFIRMED -> COMPLETED
        if (r.getStatus() == ReservationStatus.COMPLETED || r.getStatus() == ReservationStatus.CANCELLED) {
            throw new ConflictException("Cannot change status of a completed or cancelled reservation");
        }

        // 其他更复杂的流可在这里判断
        r.setStatus(newStatus);
        return reservationRepository.save(r);
    }

    /**
     * 查询给定餐厅在某个时刻可用的桌子（简单实现）
     */
    @Transactional(readOnly = true)
    public List<DiningTable> findAvailableTables(Long restaurantId, LocalDateTime reservationTime) {
        var restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new NotFoundException("Restaurant not found: " + restaurantId));

        // 获取餐厅所有桌子
        List<DiningTable> tables = tableRepository.findByRestaurantId(restaurantId);

        // 过滤出没有冲突的桌子
        return tables.stream().filter(table -> {
            // capacity not checked here - caller can filter by guests
            LocalDateTime windowStart = reservationTime.minusMinutes(RESERVATION_DURATION_MINUTES);
            LocalDateTime windowEnd = reservationTime.plusMinutes(RESERVATION_DURATION_MINUTES);
            List<Reservation> nearby = reservationRepository.findByTableIdAndReservationTimeBetween(table.getId(), windowStart, windowEnd);
            return nearby.stream()
                    .noneMatch(existing ->
                            existing.getStatus() != ReservationStatus.CANCELLED &&
                                    // overlap check
                                    existing.getReservationTime().isBefore(reservationTime.plusMinutes(RESERVATION_DURATION_MINUTES)) &&
                                    reservationTime.isBefore(existing.getReservationTime().plusMinutes(RESERVATION_DURATION_MINUTES))
                    );
        }).collect(Collectors.toList());
    }
}

