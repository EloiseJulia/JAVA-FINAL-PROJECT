package com.restaurant.reservation_api.repository;

import com.restaurant.reservation_api.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
}
