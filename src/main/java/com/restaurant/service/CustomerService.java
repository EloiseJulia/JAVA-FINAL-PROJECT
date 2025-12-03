package com.restaurant.service;

import com.restaurant.dto.request.CreateCustomerRequest;
import com.restaurant.dto.response.CustomerSummaryResponse;
import com.restaurant.dto.response.ReservationResponse;
import java.util.List;

public interface CustomerService {
    // Functional Requirement 3: Register a new customer
    CustomerSummaryResponse registerCustomer(CreateCustomerRequest request);

    // Functional Requirement 3: View customer profile
    CustomerSummaryResponse getCustomerById(Long customerId);

    // Functional Requirement 2: View customer's reservation history
    List<ReservationResponse> getCustomerReservationHistory(Long customerId);
}
