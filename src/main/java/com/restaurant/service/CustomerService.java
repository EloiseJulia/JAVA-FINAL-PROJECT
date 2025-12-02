package com.restaurant.service;

import com.restaurant.model.dto.request.CreateCustomerRequest;
import com.restaurant.model.dto.response.CustomerResponse;
import com.restaurant.model.dto.response.CustomerSummaryResponse;
import com.restaurant.model.entity.Customer;
import com.restaurant.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class CustomerService {

    private final CustomerRepository customerRepository;

    /**
     * 创建新顾客
     */
    public CustomerResponse createCustomer(CreateCustomerRequest request) {
        log.info("Creating new customer: {}", request.getEmail());

        // 检查邮箱是否已存在
        if (customerRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Customer with email '" + request.getEmail() + "' already exists");
        }

        Customer customer = new Customer();
        customer.setName(request.getName());
        customer.setEmail(request.getEmail());
        customer.setPhone(request.getPhone());

        Customer savedCustomer = customerRepository.save(customer);
        log.info("Customer created successfully with id: {}", savedCustomer.getId());

        return CustomerResponse.from(savedCustomer);
    }

    /**
     * 根据ID获取顾客
     */
    @Transactional(readOnly = true)
    public CustomerResponse getCustomerById(Long id) {
        log.info("Fetching customer by id: {}", id);
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer not found with id: " + id));

        return CustomerResponse.from(customer);
    }

    /**
     * 根据邮箱获取顾客
     */
    @Transactional(readOnly = true)
    public CustomerResponse getCustomerByEmail(String email) {
        log.info("Fetching customer by email: {}", email);
        Customer customer = customerRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Customer not found with email: " + email));

        return CustomerResponse.from(customer);
    }

    /**
     * 获取所有顾客
     */
    @Transactional(readOnly = true)
    public List<CustomerSummaryResponse> getAllCustomers() {
        log.info("Fetching all customers");
        return customerRepository.findAll().stream()
                .map(CustomerSummaryResponse::from)
                .collect(Collectors.toList());
    }

    /**
     * 根据姓名搜索顾客
     */
    @Transactional(readOnly = true)
    public List<CustomerSummaryResponse> searchCustomers(String name) {
        log.info("Searching customers with name containing: {}", name);
        return customerRepository.findByNameContainingIgnoreCase(name).stream()
                .map(CustomerSummaryResponse::from)
                .collect(Collectors.toList());
    }

    /**
     * 验证顾客是否存在
     */
    @Transactional(readOnly = true)
    public void validateCustomerExists(Long customerId) {
        if (!customerRepository.existsById(customerId)) {
            throw new RuntimeException("Customer not found with id: " + customerId);
        }
    }

    /**
     * 获取顾客实体（内部使用）
     */
    @Transactional(readOnly = true)
    public Customer getCustomerEntity(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer not found with id: " + id));
    }

    /**
     * 查找或创建顾客（根据邮箱和电话）
     */
    public Customer findOrCreateCustomer(String name, String email, String phone) {
        log.info("Finding or creating customer: {}", email);

        return customerRepository.findByEmailAndPhone(email, phone)
                .orElseGet(() -> {
                    Customer newCustomer = new Customer(name, email, phone);
                    return customerRepository.save(newCustomer);
                });
    }
}
