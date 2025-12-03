package com.restaurant.reservationapi.service;

import com.restaurant.reservationapi.dto.request.CreateCustomerRequest;
import com.restaurant.reservationapi.dto.response.CustomerResponse;
import com.restaurant.reservationapi.dto.response.ReservationResponse;
import com.restaurant.reservationapi.exception.ConflictException;
import com.restaurant.reservationapi.exception.ResourceNotFoundException;
import com.restaurant.reservationapi.model.Customer;
import com.restaurant.reservationapi.model.Reservation;
import com.restaurant.reservationapi.repository.CustomerRepository;
import com.restaurant.reservationapi.repository.ReservationRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final ReservationRepository reservationRepository;
    private final DtoMapper mapper;

    public CustomerService(CustomerRepository customerRepository,
            ReservationRepository reservationRepository,
            DtoMapper mapper) {
        this.customerRepository = customerRepository;
        this.reservationRepository = reservationRepository;
        this.mapper = mapper;
    }

    public CustomerResponse registerNewCustomer(CreateCustomerRequest request) {
        if (customerRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new ConflictException("Email address is already registered.");
        }
        Customer customer = mapper.toCustomer(request);
        Customer savedCustomer = customerRepository.save(customer);
        return mapper.toCustomerResponse(savedCustomer);
    }

    public CustomerResponse findCustomerById(Long customerId) {
        return mapper.toCustomerResponse(findCustomerEntityById(customerId));
    }

    public List<ReservationResponse> getReservationHistory(Long customerId) {
        findCustomerEntityById(customerId); // 验证是否存在
        List<Reservation> reservations = reservationRepository.findByCustomerIdOrderByStartTimeDesc(customerId);
        return reservations.stream()
                .map(mapper::toReservationResponse)
                .collect(Collectors.toList());
    }

    public Customer findCustomerEntityById(Long customerId) {
        return customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + customerId));
    }
}