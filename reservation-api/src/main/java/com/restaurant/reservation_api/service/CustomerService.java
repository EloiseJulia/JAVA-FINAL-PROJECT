package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.CreateCustomerRequest;
import com.restaurant.reservation_api.dto.response.CustomerResponse;
import com.restaurant.reservation_api.model.Customer;

public interface CustomerService {
    Customer createCustomer(CreateCustomerRequest request);
    CustomerResponse getCustomerProfile(Long id);
    Customer getCustomerById(Long id);
}