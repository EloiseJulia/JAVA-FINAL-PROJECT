package com.restaurant.controller;

import com.restaurant.dto.request.CreateCustomerRequest;
import com.restaurant.dto.response.CustomerResponse;
import com.restaurant.dto.response.ReservationResponse;
import com.restaurant.dto.response.ReservationResponseMapper;
import com.restaurant.entity.Customer;
import com.restaurant.service.CustomerService;
import com.restaurant.service.ReservationService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customerService;
    private final ReservationService reservationService;

    public CustomerController(
            CustomerService customerService,
            ReservationService reservationService
    ) {
        this.customerService = customerService;
        this.reservationService = reservationService;
    }

    @PostMapping
    public CustomerResponse create(
            @Valid @RequestBody CreateCustomerRequest request
    ) {
        Customer customer = new Customer();
        customer.setFullName(request.fullName());
        customer.setEmail(request.email());
        customer.setPhone(request.phone());
        return toResponse(customerService.create(customer));
    }

    @GetMapping("/{id}")
    public CustomerResponse getById(@PathVariable Long id) {
        return toResponse(customerService.getById(id));
    }

    @GetMapping
    public List<CustomerResponse> getAll() {
        return customerService
                .getAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @GetMapping("/{id}/reservations")
    public List<ReservationResponse> getReservations(@PathVariable Long id) {
        return reservationService
                .getByCustomer(id)
                .stream()
                .map(ReservationResponseMapper::toResponse)
                .toList();
    }

    private CustomerResponse toResponse(Customer customer) {
        CustomerResponse response = new CustomerResponse();
        response.setId(customer.getId());
        response.setFullName(customer.getFullName());
        response.setEmail(customer.getEmail());
        response.setPhone(customer.getPhone());
        return response;
    }
}



