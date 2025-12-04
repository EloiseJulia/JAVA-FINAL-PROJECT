package com.restaurant.reservation_api.repository;
import com.restaurant.reservation_api.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.time.LocalTime;
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    @Query("SELECT COUNT(r) > 0 FROM Reservation r WHERE r.table = :table AND r.date = :date AND r.status != :status AND ((r.time >= :startTime AND r.time < :endTime) OR (:reqTime >= r.time AND :reqTime < :endTime))")
    boolean existsConflict(@Param("table") TableEntity table, @Param("date") LocalDate date, @Param("status") ReservationStatus status, @Param("startTime") LocalTime startTime, @Param("endTime") LocalTime endTime, @Param("reqTime") LocalTime reqTime);
}