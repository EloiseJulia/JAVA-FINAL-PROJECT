package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.CreateCustomerRequest;
import com.restaurant.reservation_api.dto.request.LoginRequest;
import com.restaurant.reservation_api.exception.ConflictException;
import com.restaurant.reservation_api.exception.InvalidCredentialsException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.model.Customer;
import com.restaurant.reservation_api.model.UserRole;
import com.restaurant.reservation_api.repository.CustomerRepository;
import com.restaurant.reservation_api.security.JwtUtil;
import com.restaurant.reservation_api.util.MessageConstants;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Collections;

@Service
@Transactional
public class CustomerService implements UserDetailsService {

    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public CustomerService(CustomerRepository c, PasswordEncoder p, JwtUtil j) {
        this.customerRepository = c;
        this.passwordEncoder = p;
        this.jwtUtil = j;
    }

    public Customer registerCustomer(CreateCustomerRequest request) {
        if (customerRepository.existsByEmail(request.email())) {
            throw new ConflictException(MessageConstants.EMAIL_ALREADY_EXISTS);
        }
        Customer customer = new Customer();
        customer.setFirstName(request.firstName());
        customer.setLastName(request.lastName());
        customer.setEmail(request.email());
        customer.setPhoneNumber(request.phoneNumber());
        customer.setPassword(passwordEncoder.encode(request.password()));
        customer.setRole(UserRole.ROLE_USER.name());
        return customerRepository.save(customer);
    }

    public String login(LoginRequest request) {
        Customer customer = customerRepository.findByEmail(request.email())
                .orElseThrow(() -> new InvalidCredentialsException(MessageConstants.INVALID_CREDENTIALS));

        if (!passwordEncoder.matches(request.password(), customer.getPassword())) {

            throw new InvalidCredentialsException(MessageConstants.INVALID_CREDENTIALS);
        }
        return jwtUtil.generateToken(customer.getEmail(), customer.getRole());
    }

    @Transactional(readOnly = true)
    public Customer getCustomerById(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(MessageConstants.CUSTOMER_NOT_FOUND));
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Customer customer = customerRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException(MessageConstants.CUSTOMER_NOT_FOUND));
        return new User(
                customer.getEmail(),
                customer.getPassword(),
                Collections.singletonList(new SimpleGrantedAuthority(customer.getRole())));
    }
}