package com.restaurant.repository;

import com.restaurant.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.Optional;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    Optional<Reservation> findByTableIdAndReservationDateAndTimeSlotAndStatusIn(
            Long tableId, LocalDate date, int slot, java.util.List<ReservationStatus> status);
}