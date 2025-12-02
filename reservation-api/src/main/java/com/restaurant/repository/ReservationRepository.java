package com.restaurant.repository;

import com.restaurant.entity.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByCustomerId(Long customerId);

    // 用于检查时间冲突
    List<Reservation> findByTableIdAndReservationTimeBetween(
            Long tableId, LocalDateTime start, LocalDateTime end);
}