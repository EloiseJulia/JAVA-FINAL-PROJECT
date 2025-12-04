package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.CreateCustomerRequest;
import com.restaurant.reservation_api.dto.response.CustomerResponse;
import com.restaurant.reservation_api.dto.response.ReservationResponse;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.exception.ValidationException;
import com.restaurant.reservation_api.mapper.CustomerMapper;
import com.restaurant.reservation_api.mapper.ReservationMapper;
import com.restaurant.reservation_api.model.Customer;
import com.restaurant.reservation_api.model.ReservationStatus;
import com.restaurant.reservation_api.repository.CustomerRepository;
import com.restaurant.reservation_api.repository.ReservationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final ReservationRepository reservationRepository;

    public CustomerService(CustomerRepository customerRepository, ReservationRepository reservationRepository) {
        this.customerRepository = customerRepository;
        this.reservationRepository = reservationRepository;
    }

    public CustomerResponse createCustomer(CreateCustomerRequest request) {
        if (customerRepository.existsByEmailIgnoreCase(request.getEmail())) {
            throw new ValidationException("Email is already registered");
        }
        Customer customer = new Customer();
        customer.setFirstName(request.getFirstName());
        customer.setLastName(request.getLastName());
        customer.setEmail(request.getEmail());
        customer.setPhone(request.getPhone());
        Customer saved = customerRepository.save(customer);
        return CustomerMapper.toCustomerResponse(saved);
    }

    @Transactional(readOnly = true)
    public CustomerResponse getCustomer(Long customerId) {
        Customer customer = findCustomer(customerId);
        return CustomerMapper.toCustomerResponse(customer);
    }

    @Transactional(readOnly = true)
    public List<ReservationResponse> getCustomerReservations(Long customerId, ReservationStatus status) {
        Customer customer = findCustomer(customerId);
        return reservationRepository.findByCustomerIdOrderByReservationStartDesc(customer.getId())
                .stream()
                .filter(reservation -> status == null || reservation.getStatus() == status)
                .map(ReservationMapper::toReservationResponse)
                .toList();
    }

    private Customer findCustomer(Long customerId) {
        Optional<Customer> customer = customerRepository.findById(customerId);
        return customer.orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
    }
}
