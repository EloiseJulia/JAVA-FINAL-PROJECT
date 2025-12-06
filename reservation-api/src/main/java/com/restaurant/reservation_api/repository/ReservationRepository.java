package com.restaurant.reservation_api.repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.restaurant.reservation_api.model.ReservationModel;

@Repository
public interface ReservationRepository extends JpaRepository<ReservationModel, Long> {

    List<ReservationModel> findByDate(LocalDateTime date);

    List<ReservationModel> findByTimeSegment(String timeSegment);

    List<ReservationModel> findByDinnerCount(Integer dinnerCount);

    List<ReservationModel> findByStatus(String status);
}