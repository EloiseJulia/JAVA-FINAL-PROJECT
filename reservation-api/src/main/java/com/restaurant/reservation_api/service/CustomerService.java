package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.CreateCustomerRequest;
import com.restaurant.reservation_api.dto.response.CustomerResponse;
import com.restaurant.reservation_api.dto.response.CustomerSummaryResponse;
import com.restaurant.reservation_api.dto.response.ReservationSummaryResponse;
import com.restaurant.reservation_api.exception.ConflictException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.model.Customer;
import com.restaurant.reservation_api.model.Reservation;
import com.restaurant.reservation_api.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class CustomerService {
    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public CustomerSummaryResponse createCustomer(CreateCustomerRequest request) {
        if (customerRepository.existsByEmail(request.email())) {
            throw new ConflictException("Customer with email " + request.email() + " already exists");
        }

        Customer customer = new Customer(
            request.name(),
            request.email(),
            request.phone()
        );
        Customer saved = customerRepository.save(customer);
        return mapToSummaryResponse(saved);
    }

    @Transactional(readOnly = true)
    public CustomerResponse getCustomerById(Long id) {
        Customer customer = findCustomerById(id);
        return mapToResponse(customer);
    }

    private Customer findCustomerById(Long id) {
        return customerRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + id));
    }

    private CustomerResponse mapToResponse(Customer customer) {
        List<ReservationSummaryResponse> reservations = customer.getReservations().stream()
            .map(this::mapReservationToSummary)
            .collect(Collectors.toList());

        return new CustomerResponse(
            customer.getId(),
            customer.getName(),
            customer.getEmail(),
            customer.getPhone(),
            reservations
        );
    }

    private CustomerSummaryResponse mapToSummaryResponse(Customer customer) {
        return new CustomerSummaryResponse(
            customer.getId(),
            customer.getName(),
            customer.getEmail(),
            customer.getPhone()
        );
    }

    private ReservationSummaryResponse mapReservationToSummary(Reservation reservation) {
        return new ReservationSummaryResponse(
            reservation.getId(),
            reservation.getTable().getId(),
            reservation.getTable().getTableNumber(),
            reservation.getTable().getRestaurant().getName(),
            reservation.getReservationDateTime(),
            reservation.getNumberOfGuests(),
            reservation.getStatus()
        );
    }
}

