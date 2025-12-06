package com.restaurant.reservation_api.repository;

import com.restaurant.reservation_api.model.Reservation;
import com.restaurant.reservation_api.model.Table;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByTableAndReservationTimeBetween(
            Table table, LocalDateTime start, LocalDateTime end);

    List<Reservation> findByCustomerId(Long customerId);
}