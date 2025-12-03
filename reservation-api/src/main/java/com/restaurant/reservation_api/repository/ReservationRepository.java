package com.restaurant.reservation_api.repository;

import com.restaurant.reservation_api.model.Reservation;
import com.restaurant.reservation_api.model.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    List<Reservation> findByTableIdAndReservationTimeAndStatusNot(
            Long tableId, LocalDateTime reservationTime, ReservationStatus status);

    List<Reservation> findByCustomerId(Long customerId);
}