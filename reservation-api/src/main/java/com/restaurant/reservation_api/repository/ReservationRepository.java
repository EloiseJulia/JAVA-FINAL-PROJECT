package com.restaurant.reservation_api.repository;

import com.restaurant.reservation_api.model.Reservation;
import com.restaurant.reservation_api.model.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {

       @Query("SELECT r FROM Reservation r WHERE r.tableEntity.id = :tableId " +
                     "AND r.reservationTime BETWEEN :start AND :end " +
                     "AND r.status NOT IN :cancelledStatuses")
       List<Reservation> findConflictingReservations(
                     @Param("tableId") Long tableId,
                     @Param("start") LocalDateTime start,
                     @Param("end") LocalDateTime end,
                     @Param("cancelledStatuses") List<ReservationStatus> cancelledStatuses);

       // ✅ 正确：通过 customer.id 查询（因为 Reservation 有 @ManyToOne Customer）
       List<Reservation> findByCustomerIdOrderByReservationTimeDesc(Long customerId);
}