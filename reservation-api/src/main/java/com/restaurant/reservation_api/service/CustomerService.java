// service/CustomerService.java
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
    private final CustomerRepository customerRepository;

    public CustomerResponse createCustomer(CreateCustomerRequest req) {
        Customer customer = Customer.builder()
                .name(req.getName())
                .email(req.getEmail())
                .phone(req.getPhone())
                .build();
        customer = customerRepository.save(customer);
        return CustomerResponse.builder()
                .id(customer.getId()).name(customer.getName())
                .email(customer.getEmail()).phone(customer.getPhone())
                .build();
    }

    public CustomerResponse getCustomer(Long id) {
        Customer c = customerRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("客户不存在"));
        return CustomerResponse.builder()
                .id(c.getId()).name(c.getName())
                .email(c.getEmail()).phone(c.getPhone())
                .build();
    }
}