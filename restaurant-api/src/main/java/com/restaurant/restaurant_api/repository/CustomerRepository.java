package com.restaurant.restaurant_api.repository;

import com.restaurant.restaurant_api.model.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.List;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    Optional<Customer> findByEmail(String email);

    Optional<Customer> findByPhone(String phone);

    List<Customer> findByFirstNameContaining(String firstName);

    List<Customer> findByLastNameContaining(String lastName);

    List<Customer> findByFirstNameContainingAndLastNameContaining(String firstName, String lastName);
}
