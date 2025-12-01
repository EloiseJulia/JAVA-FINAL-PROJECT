package com.restaurant.reservation_api.repository;

import com.restaurant.reservation_api.model.Reservation;
import com.restaurant.reservation_api.model.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByCustomerId(Long customerId);

    List<Reservation> findByTableId(Long tableId);

    List<Reservation> findByStatus(ReservationStatus status);

    @Query("SELECT r FROM Reservation r WHERE r.table.id = :tableId " +
            "AND r.reservationDateTime = :reservationDateTime " +
            "AND r.status IN :activeStatuses")
    Optional<Reservation> findConflictingReservation(
            @Param("tableId") Long tableId,
            @Param("reservationDateTime") LocalDateTime reservationDateTime,
            @Param("activeStatuses") List<ReservationStatus> activeStatuses);

    @Query("SELECT r FROM Reservation r WHERE r.table.id = :tableId " +
            "AND r.reservationDateTime BETWEEN :startTime AND :endTime " +
            "AND r.status IN :activeStatuses")
    List<Reservation> findOverlappingReservations(
            @Param("tableId") Long tableId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            @Param("activeStatuses") List<ReservationStatus> activeStatuses);

    @Query("SELECT r FROM Reservation r WHERE r.customer.id = :customerId " +
            "ORDER BY r.reservationDateTime DESC")
    List<Reservation> findReservationsByCustomerOrderByDateDesc(@Param("customerId") Long customerId);
}
