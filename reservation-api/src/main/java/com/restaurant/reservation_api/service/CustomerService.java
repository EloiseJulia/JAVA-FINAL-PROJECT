package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.CreateCustomerRequest;
import com.restaurant.reservation_api.dto.response.CustomerResponse;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.exception.ValidationException;
import com.restaurant.reservation_api.model.Customer;
import com.restaurant.reservation_api.model.Reservation;
import com.restaurant.reservation_api.repository.CustomerRepository;
import com.restaurant.reservation_api.repository.ReservationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final ReservationRepository reservationRepository;

    public CustomerService(CustomerRepository customerRepository, ReservationRepository reservationRepository) {
        this.customerRepository = customerRepository;
        this.reservationRepository = reservationRepository;
    }

    @Transactional
    public CustomerResponse createCustomer(CreateCustomerRequest req) {
        Customer customer = new Customer(req.getName(), req.getEmail(), req.getPhoneNumber());
        Customer saved = customerRepository.save(customer);
        return toDto(saved);
    }

    public Optional<CustomerResponse> findById(Long id) {
        return customerRepository.findById(id).map(this::toDto);
    }

    public Optional<CustomerResponse> findByEmail(String email) {
        return customerRepository.findByEmail(email).map(this::toDto);
    }

    public List<CustomerResponse> searchByName(String name) {
        return customerRepository.findByNameContainingIgnoreCase(name).stream().map(this::toDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public CustomerResponse updateCustomer(Long id, CreateCustomerRequest req) {
        return customerRepository.findById(id).map(c -> {
            c.setName(req.getName());
            c.setEmail(req.getEmail());
            c.setPhoneNumber(req.getPhoneNumber());
            Customer updated = customerRepository.save(c);
            return toDto(updated);
        }).orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + id));
    }

    @Transactional
    public void deleteCustomer(Long id) {
        customerRepository.deleteById(id);
    }

    private CustomerResponse toDto(Customer c) {
        CustomerResponse resp = new CustomerResponse();
        resp.setId(c.getId());
        resp.setName(c.getName());
        resp.setEmail(c.getEmail());
        resp.setPhoneNumber(c.getPhoneNumber());
        resp.setCreatedAt(c.getCreatedAt());
        resp.setUpdatedAt(c.getUpdatedAt());

        long pending = reservationRepository.countByCustomerIdAndStatus(c.getId(), Reservation.Status.PENDING);
        long confirmed = reservationRepository.countByCustomerIdAndStatus(c.getId(), Reservation.Status.CONFIRMED);
        int active = (int) (pending + confirmed);
        resp.setActiveReservationsCount(active);
        return resp;
    }
}
