package com.restaurant.controller;

import com.restaurant.dto.common.ApiResponse;
import com.restaurant.dto.request.CreateCustomerRequest;
import com.restaurant.dto.response.CustomerResponse;
import com.restaurant.dto.response.ReservationResponse;
import com.restaurant.service.CustomerService;
import com.restaurant.service.ReservationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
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
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<CustomerResponse> registerCustomer(@Valid @RequestBody CreateCustomerRequest request) {
        return ApiResponse.success("Customer registered successfully",
                customerService.registerCustomer(request));
    }

    @GetMapping("/{id}")
    public ApiResponse<CustomerResponse> getCustomer(@PathVariable Long id) {
        return ApiResponse.success(customerService.getCustomer(id));
    }

    @GetMapping("/{id}/reservations")
    public ApiResponse<List<ReservationResponse>> getCustomerReservations(@PathVariable Long id) {
        return ApiResponse.success(reservationService.getCustomerReservations(id));
    }
}