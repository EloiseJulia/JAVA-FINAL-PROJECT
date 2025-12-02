package com.restaurant.repository;

import com.restaurant.model.Reservation;
import com.restaurant.model.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByCustomerId(Long customerId);

    List<Reservation> findByRestaurantId(Long restaurantId);

    List<Reservation> findByTableId(Long tableId);

    @Query("SELECT r FROM Reservation r WHERE r.table.id = :tableId " +
            "AND r.reservationDate = :date " +
            "AND r.reservationTime = :time " +
            "AND r.status NOT IN :excludedStatuses")
    List<Reservation> findConflictingReservations(
            @Param("tableId") Long tableId,
            @Param("date") LocalDate date,
            @Param("time") LocalTime time,
            @Param("excludedStatuses") List<ReservationStatus> excludedStatuses);

    @Query("SELECT r FROM Reservation r WHERE r.table.id = :tableId " +
            "AND r.reservationDate = :date " +
            "AND r.status NOT IN :excludedStatuses")
    List<Reservation> findByTableAndDate(
            @Param("tableId") Long tableId,
            @Param("date") LocalDate date,
            @Param("excludedStatuses") List<ReservationStatus> excludedStatuses);
}