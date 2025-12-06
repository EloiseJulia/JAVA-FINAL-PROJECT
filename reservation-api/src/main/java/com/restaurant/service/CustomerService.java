package com.restaurant.service;

import com.restaurant.dto.request.CreateCustomerRequest;
import com.restaurant.dto.response.CustomerResponse;
import com.restaurant.exception.ConflictException;
import com.restaurant.exception.NotFoundException;
import com.restaurant.model.Customer;
import com.restaurant.model.UserAccount;
import com.restaurant.model.UserRole;
import com.restaurant.repository.CustomerRepository;
import com.restaurant.repository.ReservationRepository;
import com.restaurant.repository.UserAccountRepository;
import java.util.List;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final UserAccountRepository userAccountRepository;
    private final ReservationRepository reservationRepository;
    private final PasswordEncoder passwordEncoder;

    public CustomerService(CustomerRepository customerRepository,
                           UserAccountRepository userAccountRepository,
                           ReservationRepository reservationRepository,
                           PasswordEncoder passwordEncoder) {
        this.customerRepository = customerRepository;
        this.userAccountRepository = userAccountRepository;
        this.reservationRepository = reservationRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public CustomerResponse createCustomer(CreateCustomerRequest request) {
        userAccountRepository.findByEmail(request.email())
                .ifPresent(existing -> {
                    throw new ConflictException("Email %s already registered".formatted(request.email()));
                });
        Customer customer = new Customer(request.name(), request.email(), request.phone());
        Customer savedCustomer = customerRepository.save(customer);
        UserAccount account = new UserAccount(
                request.email(),
                passwordEncoder.encode(request.password()),
                UserRole.CUSTOMER,
                savedCustomer
        );
        userAccountRepository.save(account);
        return toResponse(savedCustomer);
    }

    @Transactional(readOnly = true)
    public CustomerResponse getCustomer(Long id) {
        return toResponse(getCustomerEntity(id));
    }

    @Transactional(readOnly = true)
    public List<CustomerResponse> getAllCustomers() {
        return customerRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public void deleteCustomer(Long id) {
        Customer customer = getCustomerEntity(id);
        
        // 1. Delete User Account (found by email)
        userAccountRepository.findByEmail(customer.getEmail())
                .ifPresent(userAccountRepository::delete);
                
        // 2. Delete Reservations (manual cascade)
        reservationRepository.findByCustomerIdOrderByStartTimeDesc(id)
                .forEach(reservationRepository::delete);

        // 3. Delete Customer
        customerRepository.delete(customer);
    }

    @Transactional(readOnly = true)
    public Customer getCustomerEntity(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Customer %d not found".formatted(id)));
    }

    private CustomerResponse toResponse(Customer customer) {
        return new CustomerResponse(
                customer.getId(),
                customer.getName(),
                customer.getEmail(),
                customer.getPhone(),
                customer.getLoyaltyPoints() // Include loyalty points
        );
    }
}