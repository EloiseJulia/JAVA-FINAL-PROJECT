package com.restaurant.dto.response;

import com.restaurant.entity.Reservation;

public final class ReservationResponseMapper {

    private ReservationResponseMapper() {
    }

    public static ReservationResponse toResponse(Reservation reservation) {
        ReservationResponse response = new ReservationResponse();
        response.setId(reservation.getId());
        response.setRestaurantId(reservation.getRestaurant().getId());
        response.setTableId(reservation.getTable().getId());
        response.setCustomerId(reservation.getCustomer().getId());
        response.setReservationDate(reservation.getReservationDate().toString());
        response.setStartTime(reservation.getStartTime().toString());
        response.setGuestCount(reservation.getGuestCount());
        response.setStatus(reservation.getStatus().name());
        return response;
    }
}




