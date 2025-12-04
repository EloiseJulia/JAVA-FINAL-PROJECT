// util/DtoConverter.java
package com.restaurant.reservationapi.util;

import com.restaurant.reservationapi.dto.response.ReservationResponse;
import com.restaurant.reservationapi.dto.response.CustomerResponse;
import com.restaurant.reservationapi.dto.response.RestaurantResponse;
import com.restaurant.reservationapi.dto.response.TableResponse;
import com.restaurant.reservationapi.model.Customer;
import com.restaurant.reservationapi.model.Restaurant;
import com.restaurant.reservationapi.model.DiningTable;
import com.restaurant.reservationapi.model.Reservation;
import org.springframework.stereotype.Component;

@Component
public class DtoConverter {

    public ReservationResponse toReservationResponse(Reservation reservation) {
        if (reservation == null) {
            return null;
        }

        CustomerResponse customerResponse = toCustomerResponse(reservation.getCustomer());
        RestaurantResponse restaurantResponse = toRestaurantResponse(reservation.getTable().getRestaurant());
        TableResponse tableResponse = toTableResponse(reservation.getTable());

        return new ReservationResponse(
                reservation.getId(),
                reservation.getReservationTime(),
                reservation.getEndTime(),
                reservation.getNumberOfGuests(),
                reservation.getStatus(),
                customerResponse,
                tableResponse,
                restaurantResponse
        );
    }

    public CustomerResponse toCustomerResponse(Customer customer) {
        if (customer == null) {
            return null;
        }
        return new CustomerResponse(
                customer.getId(),
                customer.getName(),
                customer.getEmail(),
                customer.getPhoneNumber()
        );
    }

    public RestaurantResponse toRestaurantResponse(Restaurant restaurant) {
        if (restaurant == null) {
            return null;
        }
        return new RestaurantResponse(
                restaurant.getId(),
                restaurant.getName(),
                restaurant.getAddress(),
                restaurant.getPhoneNumber(),
                restaurant.getOpeningTime(),
                restaurant.getClosingTime()
        );
    }

    public TableResponse toTableResponse(DiningTable table) {
        if (table == null) {
            return null;
        }
        Restaurant restaurant = table.getRestaurant();
        return new TableResponse(
                table.getId(),
                table.getTableNumber(),
                table.getCapacity(),
                restaurant != null ? restaurant.getId() : null
        );
    }
}