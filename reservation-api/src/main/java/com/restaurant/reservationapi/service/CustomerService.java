package com.restaurant.reservationapi.service;

import com.restaurant.reservationapi.dto.request.CustomerRegistrationRequestDTO;
import com.restaurant.reservationapi.dto.response.CustomerResponseDTO;
import com.restaurant.reservationapi.exception.DuplicateResourceException;
import com.restaurant.reservationapi.exception.ResourceNotFoundException;
import com.restaurant.reservationapi.model.Customer;
import com.restaurant.reservationapi.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;

    @Transactional
    public CustomerResponseDTO registerCustomer(CustomerRegistrationRequestDTO request) {
        String normalizedEmail = normalizeEmail(request.email());
        customerRepository.findByEmail(normalizedEmail).ifPresent(existing -> {
            throw new DuplicateResourceException("Customer email already registered: " + normalizedEmail);
        });

        Customer customer = Customer.builder()
                .email(normalizedEmail)
                .name(request.name().trim())
                .phone(trimToNull(request.phone()))
                .build();

        Customer saved = customerRepository.save(customer);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public CustomerResponseDTO getCustomer(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + id));
        return toResponse(customer);
    }

    private CustomerResponseDTO toResponse(Customer customer) {
        return new CustomerResponseDTO(customer.getId(), customer.getEmail(), customer.getName(), customer.getPhone());
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase();
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
