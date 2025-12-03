// repository/ReservationRepository.java
package com.restaurant.reservationapi.repository;

import com.restaurant.reservationapi.model.Reservation;
import com.restaurant.reservationapi.model.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    List<Reservation> findByCustomerId(Long customerId);

    List<Reservation> findByTableId(Long tableId);

    List<Reservation> findByCustomerIdAndStatusIn(Long customerId, List<ReservationStatus> statuses);

    List<Reservation> findByTableIdOrderByReservationTimeDesc(Long tableId);

    @Query("SELECT r FROM Reservation r ORDER BY r.reservationTime DESC")
    List<Reservation> findAllOrderByReservationTimeDesc();

    // 修改：使用结束时间字段进行正确的冲突检测
    @Query("SELECT r FROM Reservation r WHERE r.table.id = :tableId " +
            "AND r.status IN :statuses " +
            "AND ((r.reservationTime < :endTime AND r.endTime > :startTime))")
    List<Reservation> findConflictingReservations(@Param("tableId") Long tableId,
                                                  @Param("startTime") LocalDateTime startTime,
                                                  @Param("endTime") LocalDateTime endTime,
                                                  @Param("statuses") List<ReservationStatus> statuses);

    @Query("SELECT r FROM Reservation r WHERE r.table.restaurant.id = :restaurantId AND r.reservationTime >= :startOfDay AND r.reservationTime < :endOfDay")
    List<Reservation> findByRestaurantAndDate(@Param("restaurantId") Long restaurantId,
                                              @Param("startOfDay") LocalDateTime startOfDay,
                                              @Param("endOfDay") LocalDateTime endOfDay);
}