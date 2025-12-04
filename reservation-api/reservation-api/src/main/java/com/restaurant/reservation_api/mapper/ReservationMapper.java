package com.restaurant.reservation_api.mapper;

import com.restaurant.reservation_api.dto.response.CustomerResponse;
import com.restaurant.reservation_api.dto.response.DiningTableResponse;
import com.restaurant.reservation_api.dto.response.ReservationResponse;
import com.restaurant.reservation_api.dto.response.RestaurantSummaryResponse;
import com.restaurant.reservation_api.model.Reservation;

public final class ReservationMapper {

    private ReservationMapper() {
    }

    public static ReservationResponse toReservationResponse(Reservation reservation) {
        CustomerResponse customer = CustomerMapper.toCustomerResponse(reservation.getCustomer());
        DiningTableResponse table = RestaurantMapper.toDiningTableResponse(reservation.getDiningTable());
        RestaurantSummaryResponse restaurant = RestaurantMapper
                .toRestaurantSummary(reservation.getDiningTable().getRestaurant());
        return new ReservationResponse(
                reservation.getId(),
                reservation.getStatus(),
                reservation.getPartySize(),
                reservation.getReservationStart(),
                reservation.getReservationEnd(),
                reservation.getNotes(),
                customer,
                table,
                restaurant);
    }
}
