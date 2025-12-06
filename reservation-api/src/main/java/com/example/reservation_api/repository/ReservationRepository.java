// src/main/java/com/example/reservation_api/repository/ReservationRepository.java

package com.example.reservation_api.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.reservation_api.model.Reservation; // <<< 确保导入 Optional

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    // 1. 核心冲突查询 (修复方法名和返回类型，使用正确的 JPQL 语法)
    // Service 层调用的签名是 findConflictingReservation (单数)
    @Query("SELECT r FROM Reservation r " +
           "WHERE r.table.id = :tableId AND " +
           "r.status IN ('CONFIRMED', 'PENDING') AND " +
           // 检查预订时间段 [r.reservationTime, r.reservationTime + 2 hours] 是否与请求时段 [:requestedStart, :requestedEnd] 重叠
           "((FUNCTION('DATEADD', HOUR, 2, r.reservationTime) > :requestedStart) AND (r.reservationTime < :requestedEnd))")
    Optional<Reservation> findConflictingReservation( // <<< 修正为 Service 层调用的方法名 (单数)
            @Param("tableId") Long tableId,
            @Param("requestedStart") LocalDateTime requestedStart,
            @Param("requestedEnd") LocalDateTime requestedEnd);


    // 2. 查找客户的所有预订历史
    List<Reservation> findAllByCustomerIdOrderByReservationTimeDesc(Long customerId);
}