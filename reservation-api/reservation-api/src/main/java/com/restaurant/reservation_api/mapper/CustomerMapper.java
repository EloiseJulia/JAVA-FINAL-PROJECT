package com.restaurant.reservation_api.mapper;

import com.restaurant.reservation_api.dto.response.CustomerResponse;
import com.restaurant.reservation_api.model.Customer;

public final class CustomerMapper {

    private CustomerMapper() {
    }

    public static CustomerResponse toCustomerResponse(Customer customer) {
        return new CustomerResponse(
                customer.getId(),
                customer.getFirstName(),
                customer.getLastName(),
                customer.getEmail(),
                customer.getPhone());
    }
}
