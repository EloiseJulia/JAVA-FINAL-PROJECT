package com.restaurant.reservation_api.repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.restaurant.reservation_api.domain.Reservation;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    List<Reservation> findByDiningTableIdAndDate(Long tableId, LocalDate date);

    @Query("select r from Reservation r where r.date = :date and r.diningTable.id = :tableId and r.startTime < :endTime and :startTime < r.endTime")
    List<Reservation> findOverlappingReservations(@Param("tableId") Long tableId,
                                                 @Param("date") LocalDate date,
                                                 @Param("startTime") LocalTime startTime,
                                                 @Param("endTime") LocalTime endTime);
}
package com.restaurant.reservation_api.repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.restaurant.reservation_api.domain.Reservation;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    List<Reservation> findByDiningTableIdAndDate(Long tableId, LocalDate date);

    @Query("select r from Reservation r where r.date = :date and r.diningTable.id = :tableId and r.startTime < :endTime and :startTime < r.endTime")
    List<Reservation> findOverlappingReservations(@Param("tableId") Long tableId,
                                                 @Param("date") LocalDate date,
                                                 @Param("startTime") LocalTime startTime,
                                                 @Param("endTime") LocalTime endTime);
}
