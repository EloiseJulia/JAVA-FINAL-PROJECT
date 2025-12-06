package com.restaurant.repo;

import com.restaurant.entity.Reservation;
import com.restaurant.entity.RestaurantTable;
import com.restaurant.entity.enums.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReservationRepo extends JpaRepository<Reservation, Long> {
    List<Reservation> findByCustomerId(Long customerId);

    List<Reservation> findByTableIdAndStatus(Long tableId, ReservationStatus status);

    @Query("SELECT r FROM Reservation r WHERE r.table = :table " +
            "AND r.status != :cancelledStatus " +
            "AND r.reservationTime BETWEEN :startTime AND :endTime")
    List<Reservation> findConflictingReservations(
            @Param("table") RestaurantTable table,
            @Param("cancelledStatus") ReservationStatus cancelledStatus,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);
}
