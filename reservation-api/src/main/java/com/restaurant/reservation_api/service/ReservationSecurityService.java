package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.repository.ReservationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ReservationSecurityService {

    private final ReservationRepository reservationRepository;

    public boolean isCustomerReservation(Long reservationId, Long customerId) {
        return reservationRepository.findById(reservationId)
                .map(reservation -> reservation.getCustomer().getId().equals(customerId))
                .orElse(false);
    }
}