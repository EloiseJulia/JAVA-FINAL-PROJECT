package com.restaurant.reservation_api.repository;

import com.restaurant.reservation_api.entity.Reservation;
import com.restaurant.reservation_api.entity.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    List<Reservation> findByCustomerId(Long customerId);

    // ✅ 高级版冲突检查 (Claude 建议的方案)
    // 逻辑：查找同一张桌子，且状态不是 CANCELLED，且时间在 [开始时间, 结束时间] 范围内的预约
    @Query("SELECT r FROM Reservation r WHERE r.table.id = :tableId " +
           "AND r.status != :excludedStatus " +
           "AND r.dateTime BETWEEN :startTime AND :endTime")
    List<Reservation> findConflictingReservations(
        @Param("tableId") Long tableId,
        @Param("startTime") LocalDateTime startTime,
        @Param("endTime") LocalDateTime endTime,
        @Param("excludedStatus") ReservationStatus excludedStatus
    );
}