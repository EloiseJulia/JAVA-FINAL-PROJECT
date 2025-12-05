package com.alex.restaurant.repository;

import com.alex.restaurant.entity.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
        // FIXED: Simple method - Spring Data auto-generates JPQL for by-table/date; no
        // custom syntax issues
        List<Reservation> findAllByTableIdAndDate(Long tableId, LocalDate date);
}