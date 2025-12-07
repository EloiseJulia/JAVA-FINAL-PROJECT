package com.restaurant.reservationapi.service;

import com.restaurant.reservationapi.dto.request.CustomerRegistrationRequestDTO;
import com.restaurant.reservationapi.dto.response.CustomerResponseDTO;
import com.restaurant.reservationapi.exception.BusinessException;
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
        customerRepository.findByEmail(request.email()).ifPresent(existing -> {
            throw new BusinessException("Email already registered");
        });

        Customer customer = Customer.builder()
                .email(request.email())
                .name(request.name())
                .phone(request.phone())
                .build();

        Customer saved = customerRepository.save(customer);
        return toResponse(saved);
    }

    private CustomerResponseDTO toResponse(Customer customer) {
        return new CustomerResponseDTO(customer.getId(), customer.getEmail(), customer.getName(), customer.getPhone());
    }
}
