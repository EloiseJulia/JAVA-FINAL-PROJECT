package com.restaurant.service;

import com.restaurant.dto.response.ReservationResponse;
import com.restaurant.entity.Reservation;
import org.springframework.stereotype.Component;

@Component
public class ReservationMapper {
    
    public ReservationResponse toResponse(Reservation reservation) {
        return new ReservationResponse(
            reservation.getId(),
            reservation.getTable().getId(),
            reservation.getTable().getTableNumber(),
            reservation.getTable().getRestaurant().getId(),
            reservation.getTable().getRestaurant().getName(),
            reservation.getCustomer().getId(),
            reservation.getCustomer().getName(),
            reservation.getReservationTime(),
            reservation.getPartySize(),
            reservation.getStatus(),
            reservation.getCreatedDate()
        );
    }
}