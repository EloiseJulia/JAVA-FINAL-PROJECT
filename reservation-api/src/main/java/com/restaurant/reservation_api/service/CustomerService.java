package com.restaurant.service;

import com.restaurant.dto.request.CreateCustomerRequest;
import com.restaurant.dto.response.CustomerResponse;
import com.restaurant.exception.NotFoundException;
import com.restaurant.model.Customer;
import com.restaurant.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomerService {
        private final CustomerRepository repo;

        public CustomerResponse create(CreateCustomerRequest req) {
                Customer c = repo.save(Customer.builder()
                                .name(req.getName()).email(req.getEmail()).phone(req.getPhone()).build());
                return new CustomerResponse(c.getId(), c.getName(), c.getEmail(), c.getPhone());
        }

        public CustomerResponse get(Long id) {
                Customer c = repo.findById(id).orElseThrow(() -> new NotFoundException("Customer not found"));
                return new CustomerResponse(c.getId(), c.getName(), c.getEmail(), c.getPhone());
        }
}