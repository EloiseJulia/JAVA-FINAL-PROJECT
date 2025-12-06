package com.restaurant.controller;

import com.restaurant.dto.CustomerRequest;
import com.restaurant.dto.CustomerResponse;
import com.restaurant.model.Customer;
import com.restaurant.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @PostMapping
    public ResponseEntity<CustomerResponse> create(@Valid @RequestBody CustomerRequest request,
                                                   UriComponentsBuilder uriBuilder) {
        Customer customer = toEntity(request);
        Customer saved = customerService.create(customer);
        return ResponseEntity.created(
                        uriBuilder.path("/api/customers/{id}").buildAndExpand(saved.getId()).toUri())
                .body(toResponse(saved));
    }

    private Customer toEntity(CustomerRequest request) {
        Customer customer = new Customer();
        customer.setFirstName(request.firstName());
        customer.setLastName(request.lastName());
        customer.setEmail(request.email());
        customer.setPhoneNumber(request.phoneNumber());
        return customer;
    }

    private CustomerResponse toResponse(Customer customer) {
        String fullName = customer.getFirstName() + " " + customer.getLastName();
        return new CustomerResponse(customer.getId(), fullName, customer.getEmail());
    }
}
