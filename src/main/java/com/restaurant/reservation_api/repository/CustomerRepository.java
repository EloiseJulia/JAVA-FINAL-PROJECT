package com.restaurant.reservation_api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.restaurant.reservation_api.entity.Customer;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

}
