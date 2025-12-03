package com.restaurant.reservation_api.repository;

import com.restaurant.reservation_api.model.Customer;
import com.restaurant.reservation_api.model.Reservation;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    Optional<Customer> findByEmail(String email);

    boolean existsByEmail(String email);

    Optional<Customer> findByPhoneNumber(String phoneNumber);

    List<Customer> findByNameContainingIgnoreCase(String name);

    List<Customer> findByReservationsStatusIn(Reservation.Status... statuses);
}