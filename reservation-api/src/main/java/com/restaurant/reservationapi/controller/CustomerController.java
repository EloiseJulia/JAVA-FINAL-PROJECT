package com.restaurant.reservationapi.controller;

import com.restaurant.reservationapi.dto.request.RegisterCustomerRequest;
import com.restaurant.reservationapi.dto.response.CustomerResponse;
import com.restaurant.reservationapi.service.CustomerService;
// removed unused swagger imports
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Tag(name = "Customer Management", description = "APIs for managing customers")
@RestController
@RequestMapping("/api/customers")
public class CustomerController {
    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @PostMapping
    public ResponseEntity<CustomerResponse> register(@Valid @RequestBody RegisterCustomerRequest req) {
        return new ResponseEntity<>(customerService.register(req), HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public CustomerResponse one(@PathVariable("id") Long id) {
        return customerService.getById(id);
    }

    @GetMapping
    public List<CustomerResponse> all() {
        return customerService.getAll();
    }
}
