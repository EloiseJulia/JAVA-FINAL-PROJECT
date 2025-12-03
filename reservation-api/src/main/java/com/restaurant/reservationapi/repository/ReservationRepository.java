package com.restaurant.reservationapi.repository;

import com.restaurant.reservationapi.model.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {

        @Query("SELECT r FROM Reservation r WHERE r.table.id = :tableId AND r.status NOT IN ('CANCELLED', 'COMPLETED') AND (:newStartTime < r.endTime AND :newEndTime > r.startTime)")
        List<Reservation> findConflictingReservations(@Param("tableId") Long tableId,
                        @Param("newStartTime") LocalDateTime newStartTime,
                        @Param("newEndTime") LocalDateTime newEndTime);

        List<Reservation> findByCustomerIdOrderByStartTimeDesc(Long customerId);
}