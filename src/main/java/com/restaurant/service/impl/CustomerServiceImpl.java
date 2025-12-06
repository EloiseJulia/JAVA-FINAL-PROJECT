package com.restaurant.service.impl;

import com.restaurant.dto.request.CreateCustomerRequest;
import com.restaurant.dto.response.CustomerSummaryResponse;
import com.restaurant.dto.response.ReservationResponse;
import com.restaurant.model.Customer;
import com.restaurant.repository.CustomerRepository;
import com.restaurant.service.CustomerService;
import com.restaurant.service.DtoMapper;
import com.restaurant.exception.ResourceNotFoundException;
import com.restaurant.service.ReservationService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;

    private final ReservationService reservationService;

    public CustomerServiceImpl(CustomerRepository customerRepository, ReservationService reservationService) {
        this.customerRepository = customerRepository;
        this.reservationService = reservationService;
    }

    @Override
    public CustomerSummaryResponse registerCustomer(CreateCustomerRequest request) {
        Customer customer = new Customer();
        customer.setName(request.getName());
        customer.setEmail(request.getEmail());
        customer.setPhone(request.getPhone());

        Customer savedCustomer = customerRepository.save(customer);

        return DtoMapper.mapToCustomerSummary(savedCustomer);
    }

    @Override
    public CustomerSummaryResponse getCustomerById(Long customerId) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", "id", customerId));

        return DtoMapper.mapToCustomerSummary(customer);
    }

    @Override
    public List<ReservationResponse> getCustomerReservationHistory(Long customerId) {

        customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", "id", customerId));

        return reservationService.findReservationsByCustomerId(customerId);
    }
}