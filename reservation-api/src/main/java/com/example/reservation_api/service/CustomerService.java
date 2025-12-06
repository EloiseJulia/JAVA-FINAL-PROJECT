package com.example.reservation_api.service;

import java.util.List;

import com.example.reservation_api.dto.request.CustomerRequest;
import com.example.reservation_api.dto.response.CustomerResponse;

public interface CustomerService {
    CustomerResponse createCustomer(CustomerRequest request);
    List<CustomerResponse> getAllCustomers();
    CustomerResponse getCustomerById(Long id);
}