package com.restaurant.repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.restaurant.model.entity.Reservation;
import com.restaurant.model.enums.ReservationStatus;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByCustomerId(Long customerId);
    Optional<Reservation> findByIdAndCustomerId(Long id, Long customerId);

    @Query("SELECT r FROM Reservation r WHERE r.restaurantTable.id = :tableId AND r.date = :date " +  // 更新为restaurantTable.id
           "AND r.startTime = :startTime AND r.status != :cancelledStatus")
    Optional<Reservation> findConflictingReservation(@Param("tableId") Long tableId,
                                                     @Param("date") LocalDate date,
                                                     @Param("startTime") LocalTime startTime,
                                                     @Param("cancelledStatus") ReservationStatus cancelledStatus);
}