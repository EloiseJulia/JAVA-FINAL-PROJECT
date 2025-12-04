package com.restaurant.reservation_api.repository;

import com.restaurant.reservation_api.model.Reservation;
import com.restaurant.reservation_api.model.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    @Query("""
            SELECT r FROM Reservation r
            WHERE r.diningTable.id = :tableId
              AND r.status IN :statuses
              AND r.reservationStart < :end
              AND r.reservationEnd > :start
            """)
    List<Reservation> findConflicts(@Param("tableId") Long tableId,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end,
            @Param("statuses") Collection<ReservationStatus> statuses);

    List<Reservation> findByCustomerIdOrderByReservationStartDesc(Long customerId);

    @Query("""
            SELECT r FROM Reservation r
            WHERE (:restaurantId IS NULL OR r.diningTable.restaurant.id = :restaurantId)
              AND (:status IS NULL OR r.status = :status)
              AND (:start IS NULL OR (r.reservationStart >= :start AND r.reservationStart < :end))
            ORDER BY r.reservationStart DESC
            """)
    List<Reservation> search(@Param("restaurantId") Long restaurantId,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end,
            @Param("status") ReservationStatus status);

    @Query("""
            SELECT r FROM Reservation r
            WHERE r.diningTable.id = :tableId
              AND r.reservationStart >= :start
              AND r.reservationStart < :end
            """)
    List<Reservation> findForTableAndDate(@Param("tableId") Long tableId,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end);

    @Query("""
            SELECT COUNT(r) > 0 FROM Reservation r
            WHERE r.diningTable.id = :tableId
              AND r.status IN :statuses
              AND r.reservationStart >= :now
            """)
    boolean existsFutureReservations(@Param("tableId") Long tableId,
            @Param("now") LocalDateTime now,
            @Param("statuses") Collection<ReservationStatus> statuses);
}
