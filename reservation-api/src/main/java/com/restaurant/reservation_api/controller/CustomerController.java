package com.restaurant.reservation_api.controller;

import com.restaurant.reservation_api.entity.Customer;
import com.restaurant.reservation_api.dto.request.CreateCustomerRequest;
import com.restaurant.reservation_api.dto.response.CustomerResponse;
import com.restaurant.reservation_api.service.CustomerService;
import com.restaurant.reservation_api.service.ReservationService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {
    private final CustomerService customerService;
    private final ReservationService reservationService;

    public CustomerController(CustomerService customerService, ReservationService reservationService) {
        this.customerService = customerService;
        this.reservationService = reservationService;
    }

    @PostMapping
    public CustomerResponse create(@Validated @RequestBody CreateCustomerRequest customerRequest) {
        return customerService.create(customerRequest);
    }

    @GetMapping("/{id}")
    public CustomerResponse get(@PathVariable Long id) {
        Customer customer = customerService.findEntity(id);
        return new CustomerResponse(customer.getId(), customer.getName(), customer.getEmail(), customer.getPhone());
    }

    @GetMapping("/{id}/reservations")
    public List<?> history(@PathVariable Long id) {
        return reservationService.findByCustomer(id);
    }
}
