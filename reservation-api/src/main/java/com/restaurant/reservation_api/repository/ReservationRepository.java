package com.restaurant.reservation_api.repository;

import com.restaurant.reservation_api.entity.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    // 1. 查找某个客户的所有预订历史
    List<Reservation> findByCustomerId(Long customerId);

    // 2. 检查特定桌子在特定时间段内是否有冲突的预订
    // 逻辑：如果在我们要预订的时间段内，这张桌子已经有状态不是 CANCELLED 的预订，则视为冲突
    @Query("SELECT r FROM Reservation r " +
            "WHERE r.table.id = :tableId " +
            "AND r.status != 'CANCELLED' " +
            "AND (" +
            "   (r.reservationTime < :endTime AND r.reservationTime >= :startTime)" +
            ")")
    List<Reservation> findConflictingReservations(
            @Param("tableId") Long tableId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);
}