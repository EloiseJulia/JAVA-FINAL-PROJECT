package com.restaurant.reservationapi.repository;

import com.restaurant.reservationapi.model.Reservation;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    @Query("""
            SELECT COUNT(r) > 0
            FROM Reservation r
            WHERE r.table.id = :tableId
              AND r.status NOT IN (
                    com.restaurant.reservationapi.model.ReservationStatus.CANCELLED,
                    com.restaurant.reservationapi.model.ReservationStatus.NO_SHOW)
              AND r.reservationTime < :requestedEnd
              AND r.endTime > :requestedStart
            """)
    boolean existsConflictingReservation(
            @Param("tableId") Long tableId,
            @Param("requestedStart") LocalDateTime requestedStart,
            @Param("requestedEnd") LocalDateTime requestedEnd);

    List<Reservation> findAllByCustomerIdOrderByReservationTimeDesc(Long customerId);
}
