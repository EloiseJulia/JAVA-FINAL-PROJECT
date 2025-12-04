// 修改文件：src/main/java/com/restaurant/reservation_api/repository/ReservationRepository.java

package com.restaurant.reservation_api.repository; // 注意包名稍后要改

import com.restaurant.reservation_api.model.Reservation;
import com.restaurant.reservation_api.model.ReservationStatus;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    @Query("SELECT CASE WHEN COUNT(r) > 0 THEN true ELSE false END " +
            "FROM Reservation r " +
            "WHERE r.table.id = :tableId " +
            "AND r.status <> :status " +
            "AND r.reservationTime > :startWindow " +
            "AND r.reservationTime < :endWindow")
    boolean existsConflictingReservation(
            @Param("tableId") Long tableId,
            @Param("status") ReservationStatus status,
            @Param("startWindow") LocalDateTime startWindow,
            @Param("endWindow") LocalDateTime endWindow);

    List<Reservation> findByCustomerId(Long customerId);
}