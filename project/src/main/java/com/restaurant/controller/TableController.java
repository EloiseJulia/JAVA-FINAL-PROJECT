package com.restaurant.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.stream.Collectors;

import com.restaurant.model.Customer;
import com.restaurant.service.CustomerService;
import com.restaurant.dto.request.CustomerRequest;
import com.restaurant.dto.response.CustomerResponse;

@RestController
@RequestMapping("/customers")
public class CustomerController {

    @Autowired
    private CustomerService customerService;

    @PostMapping
    public CustomerResponse createCustomer(@RequestBody CreateCustomerRequest request) {
        Customer c = customerService.createCustomer(request.getName(), request.getEmail(), request.getPhone());
        return toResponse(c);
    }

    @GetMapping("/{id}")
    public CustomerResponse getCustomer(@PathVariable Long id) {
        return toResponse(customerService.getCustomerById(id));
    }

    @GetMapping
    public List<CustomerResponse> getAllCustomers() {
        return customerService.getAllCustomers()
            .stream().map(this::toResponse).collect(Collectors.toList());
    }

    private CustomerResponse toResponse(Customer c) {
        CustomerResponse resp = new CustomerResponse();
        resp.setId(c.getId());
        resp.setName(c.getName());
        resp.setEmail(c.getEmail());
        resp.setPhone(c.getPhone());
        return resp;
    }
}
