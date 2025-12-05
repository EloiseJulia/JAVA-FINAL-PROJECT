package com.restaurant.reservation_api.repositories;

import com.restaurant.reservation_api.entities.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    List<Reservation> findByTableIdAndReservationTime(Long tableId, LocalDateTime reservationTime);
}
