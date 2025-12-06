package com.example.reservation_api.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.reservation_api.model.Reservation;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    // 核心冲突查询：查找在给定时间段内，目标桌子存在 'PENDING' 或 'CONFIRMED' 状态的预订
    // 冲突规则: 现有预订的 2 小时时段与新的预订时段 (startTime 到 endTime) 重叠。
    // 注意：我们将预订时长（2小时）的计算放在 Java/Service 层处理更安全、更标准。
    @Query("SELECT r FROM Reservation r " +
           "WHERE r.table.id = :tableId AND " +
           "r.status IN ('PENDING', 'CONFIRMED') AND " +
           "((:startTime < r.reservationTime AND :endTime > r.reservationTime) OR " +
           " (:startTime < r.reservationTime + 2 HOUR AND :endTime > r.reservationTime + 2 HOUR) OR " +
           " (r.reservationTime <= :startTime AND r.reservationTime + 2 HOUR >= :endTime))")
    List<Reservation> findConflictingReservations(
            @Param("tableId") Long tableId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);


    // COMMIT 11: 查找客户的所有预订历史
    // Spring Data JPA 会自动生成查询，并按预订时间降序排列
    List<Reservation> findAllByCustomerIdOrderByReservationTimeDesc(Long customerId);
}