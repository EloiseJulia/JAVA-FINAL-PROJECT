package com.restaurant.reservation_api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.restaurant.reservation_api.model.Customer;

import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    boolean existsByEmail(String email);

    Optional<Customer> findByEmail(String email);
}
