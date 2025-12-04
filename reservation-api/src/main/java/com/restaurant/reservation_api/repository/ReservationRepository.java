package com.restaurant.reservation_api.repository;

import com.restaurant.reservation_api.model.Reservation;
import com.restaurant.reservation_api.model.ReservationStatus;
import com.restaurant.reservation_api.model.RestaurantTable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {

        @Query("""
                        SELECT CASE WHEN COUNT(r) > 0 THEN true ELSE false END
                        FROM Reservation r
                        WHERE r.table = :table
                          AND r.date = :date
                          AND r.status IN ('PENDING', 'CONFIRMED')
                          AND r.startTime < :endTime
                          AND r.endTime > :startTime
                        """)
        boolean existsByTableAndDateAndTimeOverlap(
                        @Param("table") RestaurantTable table,
                        @Param("date") LocalDate date,
                        @Param("startTime") LocalTime startTime,
                        @Param("endTime") LocalTime endTime);

        // 新增查询方法
        List<Reservation> findByStatus(ReservationStatus status);

        List<Reservation> findByDate(LocalDate date);

        List<Reservation> findByStatusAndDate(ReservationStatus status, LocalDate date);
}