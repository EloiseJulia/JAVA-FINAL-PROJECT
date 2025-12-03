// src/main/java/com/restaurant/reservation_api/repository/ReservationRepository.java
package com.restaurant.reservation_api.repository;

import com.restaurant.reservation_api.entity.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository for Reservation entities.
 */
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByCustomerId(Long customerId);

    @Query(value = "SELECT * FROM reservation r WHERE r.table_id = :tableId AND r.status != 'CANCELLED' " +
                   "AND r.reservation_time < :endTime AND :startTime < DATEADD('HOUR', 2, r.reservation_time)", 
           nativeQuery = true)
    List<Reservation> findOverlappingReservations(@Param("tableId") Long tableId, 
                                                  @Param("startTime") LocalDateTime startTime, 
                                                  @Param("endTime") LocalDateTime endTime);
}