package com.restaurant.repo;

import com.restaurant.entity.Reservation;
import com.restaurant.entity.enums.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReservationRepo extends JpaRepository<Reservation, Long> {
    List<Reservation> findByCustomerId(Long customerId);

    List<Reservation> findByTableIdAndStatus(Long tableId, ReservationStatus status);
}
