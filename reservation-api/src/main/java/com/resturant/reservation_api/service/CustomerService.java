package com.resturant.reservation_api.service;

import com.resturant.reservation_api.dto.request.CreateCustomerRequest;
import com.resturant.reservation_api.dto.request.UpdateCustomerRequest;
import com.resturant.reservation_api.dto.response.CustomerResponse;
import com.resturant.reservation_api.exception.ConflictException;
import com.resturant.reservation_api.exception.ResourceNotFoundException;
import com.resturant.reservation_api.model.Customer;
import com.resturant.reservation_api.model.Reservation;
import com.resturant.reservation_api.model.enums.ReservationStatus;
import com.resturant.reservation_api.repository.CustomerRepository;
import com.resturant.reservation_api.repository.ReservationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Customer management service
 */
@Service
@Transactional
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final ReservationRepository reservationRepository;

    public CustomerService(CustomerRepository customerRepository,
                           ReservationRepository reservationRepository) {
        this.customerRepository = customerRepository;
        this.reservationRepository = reservationRepository;
    }

    /**
     * Create customer
     */
    public CustomerResponse createCustomer(CreateCustomerRequest request) {
        // Check if email already exists
        if (customerRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new ConflictException("Customer with email '" + request.getEmail() + "' already exists");
        }

        // Check if phone number already exists
        if (customerRepository.findByPhone(request.getPhone()).isPresent()) {
            throw new ConflictException("Customer with phone '" + request.getPhone() + "' already exists");
        }

        Customer customer = new Customer();
        customer.setName(request.getName());
        customer.setPhone(request.getPhone());
        customer.setEmail(request.getEmail());

        Customer saved = customerRepository.save(customer);
        return toResponse(saved);
    }

    /**
     * Get customer by ID
     */
    @Transactional(readOnly = true)
    public CustomerResponse getCustomerById(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", id));
        return toResponse(customer);
    }

    /**
     * Get customer by email
     */
    @Transactional(readOnly = true)
    public CustomerResponse getCustomerByEmail(String email) {
        Customer customer = customerRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", "email", email));
        return toResponse(customer);
    }

    /**
     * Get customer by phone
     */
    @Transactional(readOnly = true)
    public CustomerResponse getCustomerByPhone(String phone) {
        Customer customer = customerRepository.findByPhone(phone)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", "phone", phone));
        return toResponse(customer);
    }

    /**
     * Get all customers
     */
    @Transactional(readOnly = true)
    public List<CustomerResponse> getAllCustomers() {
        List<Customer> customers = customerRepository.findAll();
        return customers.stream().map(this::toResponse).collect(Collectors.toList());
    }

    /**
     * Search customers by name
     */
    @Transactional(readOnly = true)
    public List<CustomerResponse> searchCustomers(String name) {
        List<Customer> customers = customerRepository.findByNameContaining(name);
        return customers.stream().map(this::toResponse).collect(Collectors.toList());
    }

    /**
     * Update customer information
     */
    public CustomerResponse updateCustomer(Long id, UpdateCustomerRequest request) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", id));

        // Check if email conflicts with other customers
        if (request.getEmail() != null && !request.getEmail().equals(customer.getEmail())) {
            if (customerRepository.findByEmail(request.getEmail()).isPresent()) {
                throw new ConflictException("Customer with email '" + request.getEmail() + "' already exists");
            }
            customer.setEmail(request.getEmail());
        }

        // Check if phone number conflicts with other customers
        if (request.getPhone() != null && !request.getPhone().equals(customer.getPhone())) {
            if (customerRepository.findByPhone(request.getPhone()).isPresent()) {
                throw new ConflictException("Customer with phone '" + request.getPhone() + "' already exists");
            }
            customer.setPhone(request.getPhone());
        }

        if (request.getName() != null) {
            customer.setName(request.getName());
        }

        Customer updated = customerRepository.save(customer);
        return toResponse(updated);
    }

    /**
     * Delete customer
     */
    public void deleteCustomer(Long id) {
        if (!customerRepository.existsById(id)) {
            throw new ResourceNotFoundException("Customer", id);
        }

        // Check if there are active reservations
        List<Reservation> activeReservations = reservationRepository.findByCustomerId(id).stream()
                .filter(r -> r.getStatus() == ReservationStatus.PENDING || 
                            r.getStatus() == ReservationStatus.CONFIRMED)
                .collect(Collectors.toList());

        if (!activeReservations.isEmpty()) {
            throw new ConflictException(
                    "Cannot delete customer with active reservations. Please cancel all reservations first.");
        }

        customerRepository.deleteById(id);
    }

    /**
     * Convert to response DTO
     */
    private CustomerResponse toResponse(Customer customer) {
        List<Reservation> reservations = reservationRepository.findByCustomerId(customer.getId());
        
        long activeCount = reservations.stream()
                .filter(r -> r.getStatus() == ReservationStatus.PENDING || 
                            r.getStatus() == ReservationStatus.CONFIRMED)
                .count();
        
        return new CustomerResponse(
                customer.getId(),
                customer.getName(),
                customer.getPhone(),
                customer.getEmail(),
                (int) activeCount,
                reservations.size()
        );
    }
}
