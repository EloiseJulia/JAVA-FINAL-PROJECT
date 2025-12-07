package com.restaurant.service;

import com.restaurant.dto.request.CreateCustomerRequest;
import com.restaurant.dto.response.CustomerResponse;

public interface CustomerService {
    
    CustomerResponse createCustomer(CreateCustomerRequest request);
    
    CustomerResponse getCustomerById(Long id);
}

