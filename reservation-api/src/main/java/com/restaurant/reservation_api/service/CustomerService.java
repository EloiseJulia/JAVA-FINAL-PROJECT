package com.restaurant.reservation_api.service;
import java.util.Objects;
import com.restaurant.reservation_api.dto.request.CustomerRegisterRequest;
import com.restaurant.reservation_api.entity.Customer;
import com.restaurant.reservation_api.exception.BusinessException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.repository.CustomerRepository;
import org.springframework.stereotype.Service;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    // 注册新用户
    public Customer registerCustomer(CustomerRegisterRequest request) {
        // 1. 检查邮箱是否已存在 (Business Rule)
        if (customerRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("Email already registered: " + request.getEmail());
        }

        // 2. 创建并保存用户
        Customer customer = new Customer();
        customer.setFirstName(request.getFirstName());
        customer.setLastName(request.getLastName());
        customer.setEmail(request.getEmail());
        customer.setPhoneNumber(request.getPhoneNumber());

        return customerRepository.save(customer);
    }

    // 根据 ID 获取用户
    public Customer getCustomerById(Long id) {
        return customerRepository.findById(Objects.requireNonNull(id))
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + id));
    }
}