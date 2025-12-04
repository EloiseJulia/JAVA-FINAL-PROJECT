package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.CustomerRegisterRequest;
import com.restaurant.reservation_api.dto.request.LoginRequest;
import com.restaurant.reservation_api.dto.response.AuthResponse;
import com.restaurant.reservation_api.entity.Customer;
import com.restaurant.reservation_api.exception.BusinessException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.repository.CustomerRepository;
import com.restaurant.reservation_api.security.JwtUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;

    public CustomerService(CustomerRepository customerRepository, 
                           PasswordEncoder passwordEncoder,
                           JwtUtils jwtUtils) {
        this.customerRepository = customerRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtils = jwtUtils;
    }

    // 注册用户
    public Customer registerCustomer(CustomerRegisterRequest request) {
        if (customerRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("Email already registered: " + request.getEmail());
        }

        Customer customer = new Customer();
        customer.setFirstName(request.getFirstName());
        customer.setLastName(request.getLastName());
        customer.setEmail(request.getEmail());
        customer.setPhoneNumber(request.getPhoneNumber());
        
        // 根据邮箱分配角色 (包含 "admin" 则为管理员)
        String role = request.getEmail().toLowerCase().contains("admin") 
                      ? "ROLE_ADMIN" 
                      : "ROLE_USER";
        customer.setRole(role);
        
        // ✅ 核心修复：使用请求中的密码进行加密
        customer.setPassword(passwordEncoder.encode(request.getPassword()));
        
        return customerRepository.save(customer);
    }

    // 登录逻辑
    public AuthResponse login(LoginRequest request) {
        Customer customer = customerRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BusinessException("User not found"));

        if (!passwordEncoder.matches(request.getPassword(), customer.getPassword())) {
            throw new BusinessException("Invalid password");
        }

        String token = jwtUtils.generateToken(customer.getEmail(), customer.getRole());
        return new AuthResponse(token, customer.getRole());
    }

    public Customer getCustomerById(Long id) {
        return customerRepository.findById(Objects.requireNonNull(id))
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + id));
    }
}