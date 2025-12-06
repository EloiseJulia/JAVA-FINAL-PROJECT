package com.example.reservation_api.service;

import com.example.reservation_api.dto.request.CustomerRequest;
import com.example.reservation_api.dto.response.CustomerResponse;

public interface CustomerService {
    CustomerResponse createCustomer(CustomerRequest request);
    CustomerResponse getCustomerById(Long id);
}