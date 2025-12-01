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

    @Query("SELECT r FROM Reservation r WHERE r.table.id=:tableId " +
            "AND r.reservationDateTime BETWEEN :startTime AND :endTime " +
            "AND r.status IN :statuses ")
    List<Reservation> findConflictingReservations(
            @Param("tableId") Long tableId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            @Param("statuses") List<ReservationStatus> statuses);

    @Query("SELECT r FROM Reservation r " +
            "JOIN FETCH r.table t " +
            "WHERE t.restaurant.id=:restaurantId " +
            "AND r.reservationDateTime>=:dateStart " +
            "AND r.reservationDateTime<:dateEnd " +
            "AND r.status IN :statuses")

    List<Reservation> findByRestaurantIdAndDate(
            @Param("restaurantId") Long restaurantId,
            @Param("dateStart") LocalDateTime dateStart,
            @Param("dateEnd") LocalDateTime dateEnd,
            @Param("statuses") List<ReservationStatus> statuses);

    @Query("SELECT r FROM Reservation r WHERE r.id=:id " +
            "AND r.customer.id=:customerId")
    Optional<Reservation> findByIdAndCustomerId(@Param("id") Long id, @Param("customerId") Long customerId);

}
