package com.restaurant.reservation_api.repository;

import com.restaurant.reservation_api.entity.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
        @Query("SELECT r FROM Reservation r WHERE r.table.id = :tableId AND ((r.startTime < :endTime) AND (r.endTime > :startTime)) AND r.status <> 'CANCELLED'")
        List<Reservation> findConflicting(@Param("tableId") Long tableId, @Param("startTime") LocalDateTime startTime,
                        @Param("endTime") LocalDateTime endTime);

        List<Reservation> findByCustomerIdOrderByStartTimeDesc(Long customerId);
}