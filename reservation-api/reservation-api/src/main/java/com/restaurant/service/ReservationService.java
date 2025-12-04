package com.restaurant.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.restaurant.dto.request.CreateReservationRequest;
import com.restaurant.model.Reservation;
import com.restaurant.model.ReservationStatus;
import com.restaurant.repository.ReservationRepository;

@Service
public class ReservationService {
    @Autowired
    private ReservationRepository reservationRepository;

    public Reservation createReservation(CreateReservationRequest request) {
        // Test: 先不做完整验证，只做基础检查
        if (request.getNumberOfGuests() <= 0) {
            throw new RuntimeException("Invalid number of guests");
        }

        // Test: 直接创建实体并保存
        Reservation reservation = new Reservation();

        reservation.setStatus(ReservationStatus.PENDING);

        return reservationRepository.save(reservation);
    }
}
