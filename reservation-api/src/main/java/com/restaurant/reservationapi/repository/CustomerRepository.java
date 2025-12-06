package com.restaurant.reservationapi.repository;

import com.restaurant.reservationapi.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    /**
     * Find a customer by email address, used to check if the email is already
     * registered during customer registration.
     * 
     * @param email Customer's email address
     * @return Optional containing the customer if found, empty otherwise
     */
    Optional<Customer> findByEmail(String email);
}