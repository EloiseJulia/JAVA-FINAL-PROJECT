package com.restaurant.repository;

import com.restaurant.entity.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    /**
     * 找到给定桌子在 endTime 之前开始的预约
     * 然后在 Service 层进一步判断是否重叠
     */
    @Query("SELECT r FROM Reservation r WHERE r.table.id = :tableId AND r.reservationTime < :endTime")
    List<Reservation> findPotentialOverlaps(@Param("tableId") Long tableId,
                                            @Param("endTime") LocalDateTime endTime);
}
