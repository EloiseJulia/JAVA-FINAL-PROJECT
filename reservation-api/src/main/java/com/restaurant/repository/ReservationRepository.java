package com.restaurant.repository;

import com.restaurant.entity.DiningTable;
import com.restaurant.entity.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    List<Reservation> findByTableAndReservationDate(DiningTable table, LocalDate reservationDate);

    List<Reservation> findByReservationDateAndTableIn(LocalDate reservationDate, List<DiningTable> tables);

    List<Reservation> findByCustomerIdOrderByReservationDateDesc(Long customerId);
}


