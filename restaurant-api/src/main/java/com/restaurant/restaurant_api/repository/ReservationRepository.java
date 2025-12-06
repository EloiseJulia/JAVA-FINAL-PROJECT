package com.restaurant.restaurant_api.repository;

import com.restaurant.restaurant_api.model.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    List<Reservation> findByCustomerId(Long customerId);

    List<Reservation> findByTableRestaurantId(Long restaurantId);

    Optional<Reservation> findByIdAndCustomerId(Long id, Long customerId);

    // 逻辑：查找同一张桌子，在 [earliestTime, endTime] 范围内存在的未取消预订
    @Query("SELECT COUNT(r) FROM Reservation r " +
           "WHERE r.table.id = :tableId " +
           "AND r.status != 'CANCELLED' " +
           "AND r.reservationTime < :endTime " +
           "AND r.reservationTime > :earliestTime")
    int countConflictingReservations(@Param("tableId") Long tableId,
                                     @Param("earliestTime") LocalDateTime earliestTime,
                                     @Param("endTime") LocalDateTime endTime);
}