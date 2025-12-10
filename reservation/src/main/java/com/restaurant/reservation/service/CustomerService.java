package com.restaurant.reservation.service;

import com.restaurant.reservation.dto.request.CreateCustomerRequest;
import com.restaurant.reservation.dto.response.CustomerResponse;
import com.restaurant.reservation.dto.response.ReservationResponse;
import com.restaurant.reservation.exception.BusinessConflictException;
import com.restaurant.reservation.exception.ResourceNotFoundException;
import com.restaurant.reservation.mapper.CustomerMapper;
import com.restaurant.reservation.mapper.ReservationMapper;
import com.restaurant.reservation.model.Customer;
import com.restaurant.reservation.repository.CustomerRepository;
import com.restaurant.reservation.repository.ReservationRepository;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final ReservationRepository reservationRepository;

    public CustomerService(CustomerRepository customerRepository,
                           ReservationRepository reservationRepository) {
        this.customerRepository = customerRepository;
        this.reservationRepository = reservationRepository;
    }

    public CustomerResponse createCustomer(CreateCustomerRequest request) {
        customerRepository.findByEmail(request.getEmail()).ifPresent(c -> {
            throw new BusinessConflictException("Email already exists");
        });
        Customer customer = CustomerMapper.fromRequest(request);
        Customer saved = customerRepository.save(customer);
        return CustomerMapper.toResponse(saved);
    }

    public CustomerResponse getCustomer(Long id) {
        Customer customer = customerRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
        return CustomerMapper.toResponse(customer);
    }

    public List<ReservationResponse> getReservationHistory(Long customerId) {
        if (!customerRepository.existsById(customerId)) {
            throw new ResourceNotFoundException("Customer not found");
        }
        return reservationRepository.findByCustomerIdOrderByReservationDateDesc(customerId)
            .stream()
            .map(ReservationMapper::toResponse)
            .collect(Collectors.toList());
    }
}
