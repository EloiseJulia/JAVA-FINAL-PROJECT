package com.restaurant.controller;

import com.restaurant.dto.request.CreateCustomerRequest;
import com.restaurant.dto.response.CustomerResponse;
import com.restaurant.dto.response.ReservationResponse;
import com.restaurant.dto.response.ReservationResponseMapper;
import com.restaurant.entity.Customer;
import com.restaurant.exception.AuthorizationException;
import com.restaurant.security.UserAccountDetails;
import com.restaurant.service.CustomerService;
import com.restaurant.service.ReservationService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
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
        ensureCustomerAccess(id);
        return toResponse(customerService.getById(id));
    }

    @PreAuthorize("hasRole('ADMIN')")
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
        ensureCustomerAccess(id);
        return reservationService
                .getByCustomer(id)
                .stream()
                .map(ReservationResponseMapper::toResponse)
                .toList();
    }

    private void ensureCustomerAccess(Long customerId) {
        UserAccountDetails user = currentUser();
        if (!user.isAdmin() && !customerId.equals(user.getCustomerId())) {
            throw new AuthorizationException("Cannot access data of another customer");
        }
    }

    private UserAccountDetails currentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof UserAccountDetails user)) {
            throw new AuthorizationException("Authentication required");
        }
        return user;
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



