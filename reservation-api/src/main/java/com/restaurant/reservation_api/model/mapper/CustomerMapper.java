package com.restaurant.reservation_api.model.mapper;

import com.restaurant.reservation_api.domain.Customer;
import com.restaurant.reservation_api.model.dto.CreateCustomerRequest;
import com.restaurant.reservation_api.model.dto.CustomerView;

public class CustomerMapper {
    //  map customer <-> dto

    public static Customer toEntity(CreateCustomerRequest req) {
        Customer c = new Customer();
        c.setFullName(req.fullName());
        c.setEmail(req.email());
        c.setPhone(req.phone());
        return c;
    }

    public static CustomerView toView(Customer c) {
        return new CustomerView(c.getId(), c.getFullName(), c.getEmail(), c.getPhone());
    }
}
