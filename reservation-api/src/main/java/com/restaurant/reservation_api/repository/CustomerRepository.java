package com.restaurant.reservation_api.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.restaurant.reservation_api.model.CustomerModel;

public interface CustomerRepository extends JpaRepository<CustomerModel, Long> {
    Optional<CustomerModel> findByIdentityInfo(String identityInfo);

    List<CustomerModel> findByContact(String contact);
}
