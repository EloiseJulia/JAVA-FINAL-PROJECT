// src/main/java/com/example/reservation_api/service/CustomerServiceImpl.java

package com.example.reservation_api.service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.reservation_api.dto.request.CustomerRequest;
import com.example.reservation_api.dto.response.CustomerResponse; // <<< 确保导入
import com.example.reservation_api.model.Customer; // <<< 确保导入
import com.example.reservation_api.repository.CustomerRepository;

import lombok.RequiredArgsConstructor; // <<< 确保导入

@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;

    @Override
    @Transactional // <<< 新增：添加事务注解
    public CustomerResponse createCustomer(CustomerRequest request) {
        // 检查邮箱是否已存在 (业务规则)
        if (customerRepository.findByEmail(request.getEmail()).isPresent()) {
            // 推荐抛出自定义异常，这里先使用 IllegalStateException
            throw new IllegalStateException("Email address already registered.");
        }

        Customer customer = new Customer();
        customer.setFirstName(request.getFirstName());
        customer.setLastName(request.getLastName());
        customer.setEmail(request.getEmail());
        customer.setPhone(request.getPhone());
        // 注意：如果你使用了 @AllArgsConstructor，这里使用 new Customer(...) 会更简洁。
        
        Customer savedCustomer = customerRepository.save(customer);
        return mapToCustomerResponse(savedCustomer);
    }

    @Override
    public List<CustomerResponse> getAllCustomers() { // <<< 新增：实现 getAllCustomers
        return customerRepository.findAll().stream()
                .map(this::mapToCustomerResponse)
                .collect(Collectors.toList());
    }

    @Override
    public CustomerResponse getCustomerById(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Customer not found with ID: " + id));
        return mapToCustomerResponse(customer);
    }

    private CustomerResponse mapToCustomerResponse(Customer customer) {
        return CustomerResponse.builder()
                .id(customer.getId())
                .firstName(customer.getFirstName())
                .lastName(customer.getLastName())
                .email(customer.getEmail())
                .phone(customer.getPhone())
                // 注意：CustomerResponse DTO 中没有 reservations 字段，所以不需要映射
                .build();
    }
}