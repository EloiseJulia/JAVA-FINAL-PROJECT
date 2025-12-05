package com.restaurant.reservation_api.service.reservation;

import com.restaurant.reservation_api.dto.response.ReservationResponse;
import com.restaurant.reservation_api.model.Reservation;
import com.restaurant.reservation_api.util.Constants;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class ReservationConverter {
    
    public ReservationResponse convertToResponse(Reservation reservation) {
        ReservationResponse response = new ReservationResponse();
        response.setId(reservation.getId());
        response.setReservationDate(reservation.getReservationDate());
        response.setReservationTime(reservation.getReservationTime());
        response.setNumberOfGuests(reservation.getNumberOfGuests());
        response.setStatus(reservation.getStatus().toString());
        response.setCustomerId(reservation.getCustomer().getId());
        response.setTableId(reservation.getTable().getId());
        response.setRestaurantId(reservation.getTable().getRestaurant().getId());
        response.setCreatedAt(reservation.getCreatedAt());
        response.setUpdatedAt(reservation.getUpdatedAt());
        response.setReservationEndTime(reservation.getReservationTime()
                .plusMinutes(Constants.RESERVATION_DURATION_MINUTES));
        return response;
    }
    
    public List<ReservationResponse> convertListToResponse(List<Reservation> reservations) {
        return reservations.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
}