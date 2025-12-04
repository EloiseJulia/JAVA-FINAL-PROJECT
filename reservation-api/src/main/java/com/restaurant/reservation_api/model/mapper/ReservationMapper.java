package com.restaurant.reservation_api.model.mapper;

import com.restaurant.reservation_api.domain.Reservation;
import com.restaurant.reservation_api.model.dto.ReservationView;

public class ReservationMapper {
    //  map reservation -> view

    public static ReservationView toView(Reservation r) {
        return new ReservationView(
                r.getId(),
                r.getCustomer() != null ? r.getCustomer().getId() : null,
                r.getDiningTable() != null ? r.getDiningTable().getId() : null,
                r.getRestaurant() != null ? r.getRestaurant().getId() : null,
                r.getDate(),
                r.getStartTime(),
                r.getEndTime(),
                r.getPartySize(),
                r.getStatus(),
                r.getCreatedAt()
        );
    }
}
