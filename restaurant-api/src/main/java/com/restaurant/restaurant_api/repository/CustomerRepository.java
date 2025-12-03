package com.restaurant.restaurant_api.repository;

import com.restaurant.restaurant_api.model.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
}
