package com.restaurant.reservation.mapper;

import com.restaurant.reservation.dto.request.CreateReservationRequest;
import com.restaurant.reservation.dto.response.CustomerResponse;
import com.restaurant.reservation.dto.response.ReservationResponse;
import com.restaurant.reservation.dto.response.TableResponse;
import com.restaurant.reservation.model.Customer;
import com.restaurant.reservation.model.Reservation;
import com.restaurant.reservation.model.ReservationStatus;
import com.restaurant.reservation.model.RestaurantTable;

public final class ReservationMapper {

    private ReservationMapper() {
    }

    public static ReservationResponse toResponse(Reservation reservation) {
        CustomerResponse customer = reservation.getCustomer() != null
            ? CustomerMapper.toResponse(reservation.getCustomer())
            : null;
        TableResponse table = reservation.getRestaurantTable() != null
            ? TableMapper.toResponse(reservation.getRestaurantTable())
            : null;
        return new ReservationResponse(
            reservation.getId(),
            reservation.getReservationDate(),
            reservation.getStartTime(),
            reservation.getPartySize(),
            reservation.getStatus().name(),
            customer,
            table,
            reservation.getCreatedAt()
        );
    }

    public static Reservation fromRequest(CreateReservationRequest request,
                                          Customer customer,
                                          RestaurantTable restaurantTable) {
        Reservation reservation = new Reservation();
        reservation.setReservationDate(request.getReservationDate());
        reservation.setStartTime(request.getStartTime());
        reservation.setPartySize(request.getPartySize());
        reservation.setStatus(ReservationStatus.PENDING);
        reservation.setCustomer(customer);
        reservation.setRestaurantTable(restaurantTable);
        return reservation;
    }
}
