package com.example.reservation_api.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.reservation_api.model.Reservation;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    // 核心业务查询：查找预订冲突
    // 冲突条件: (A_start < B_end) AND (A_end > B_start)
    @Query("SELECT r FROM Reservation r " +
           "WHERE r.table.id = :tableId AND r.status IN ('PENDING', 'CONFIRMED') " +
           "AND r.reservationTime < :newReservationEndTime " +       // 现有预订开始时间 < 新预订结束时间
           "AND FUNCTION('DATEADD', HOUR, 2, r.reservationTime) > :newReservationStartTime") // 现有预订结束时间 > 新预订开始时间
    List<Reservation> findConflictingReservations(
            @Param("tableId") Long tableId,
            @Param("newReservationStartTime") LocalDateTime newReservationStartTime,
            @Param("newReservationEndTime") LocalDateTime newReservationEndTime
    );

    // 查找客户的所有预订历史
    List<Reservation> findAllByCustomerIdOrderByReservationTimeDesc(Long customerId);
}