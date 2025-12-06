package com.restaurant.restaurant_api.service;

import com.restaurant.restaurant_api.model.entity.Reservation;
import com.restaurant.restaurant_api.model.entity.Customer;
import com.restaurant.restaurant_api.model.entity.Restaurant;

import java.util.List;
import java.util.Optional;

public interface ReservationService {

    Reservation createReservation(Reservation reservation);

    void cancelReservation(Long reservationId);

    List<Reservation> getAllReservations();

    List<Reservation> getReservationsByRestaurant(Restaurant restaurant);

    List<Reservation> getReservationsByCustomer(Customer customer);

    Optional<Reservation> getReservationById(Long reservationId);
}
