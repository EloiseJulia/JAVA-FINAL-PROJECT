package com.restaurant.restaurant_api.service.impl;

import com.restaurant.restaurant_api.exception.ResourceNotFoundException;
import com.restaurant.restaurant_api.model.entity.Reservation;
import com.restaurant.restaurant_api.model.entity.Customer;
import com.restaurant.restaurant_api.model.entity.Restaurant;
import com.restaurant.restaurant_api.repository.ReservationRepository;
import com.restaurant.restaurant_api.service.ReservationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ReservationServiceImpl implements ReservationService {

    private final ReservationRepository reservationRepository;

    @Autowired
    public ReservationServiceImpl(ReservationRepository reservationRepository) {
        this.reservationRepository = reservationRepository;
    }

    @Override
    public Reservation createReservation(Reservation reservation) {
        // Save the reservation to the database
        return reservationRepository.save(reservation);
    }

    @Override
    public void cancelReservation(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with ID: " + reservationId));

        // Delete the reservation
        reservationRepository.delete(reservation);
    }

    @Override
    public List<Reservation> getAllReservations() {
        // Retrieve all reservations
        return reservationRepository.findAll();
    }

    @Override
    public List<Reservation> getReservationsByRestaurant(Restaurant restaurant) {
        // Get all reservations for a specific restaurant
        return reservationRepository.findByRestaurant(restaurant);
    }

    @Override
    public List<Reservation> getReservationsByCustomer(Customer customer) {
        // Get all reservations made by a specific customer
        return reservationRepository.findByCustomer(customer);
    }

    @Override
    public Optional<Reservation> getReservationById(Long reservationId) {
        // Retrieve a reservation by its ID
        return reservationRepository.findById(reservationId);
    }
}
