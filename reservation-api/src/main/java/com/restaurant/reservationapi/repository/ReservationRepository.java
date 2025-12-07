package com.restaurant.reservationapi.repository;

import com.restaurant.reservationapi.model.Reservation;
import java.time.LocalDateTime;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    @Query("""
            SELECT CASE WHEN COUNT(r) > 0 THEN TRUE ELSE FALSE END
            FROM Reservation r
            WHERE r.table.id = :tableId
              AND r.status <> com.restaurant.reservationapi.model.ReservationStatus.CANCELLED
              AND r.reservationTime < :requestedEnd
              AND FUNCTION('DATEADD', 'MINUTE', :slotMinutes, r.reservationTime) > :requestedStart
            """)
    boolean existsConflictingReservation(
            @Param("tableId") Long tableId,
            @Param("requestedStart") LocalDateTime requestedStart,
            @Param("requestedEnd") LocalDateTime requestedEnd,
            @Param("slotMinutes") int slotMinutes);
}
