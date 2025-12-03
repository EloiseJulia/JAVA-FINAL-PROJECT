// service/CustomerService.java
package com.restaurant.reservationapi.service;

import com.restaurant.reservationapi.dto.request.CreateCustomerRequest;
import com.restaurant.reservationapi.dto.response.CustomerResponse;
import com.restaurant.reservationapi.exception.ConflictException;
import com.restaurant.reservationapi.exception.ResourceNotFoundException;
import com.restaurant.reservationapi.model.Customer;
import com.restaurant.reservationapi.repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CustomerService {

    @Autowired
    private CustomerRepository customerRepository;

    public CustomerResponse createCustomer(CreateCustomerRequest request) {
        // 检查邮箱是否已存在
        if (customerRepository.existsByEmail(request.getEmail())) {
            throw new ConflictException("邮箱已被注册: " + request.getEmail());
        }

        Customer customer = new Customer();
        customer.setName(request.getName());
        customer.setEmail(request.getEmail());
        customer.setPhoneNumber(request.getPhoneNumber());

        Customer savedCustomer = customerRepository.save(customer);
        return convertToResponse(savedCustomer);
    }

    public CustomerResponse getCustomerById(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("顾客不存在，ID: " + id));
        return convertToResponse(customer);
    }

    public List<CustomerResponse> getAllCustomers() {
        return customerRepository.findAllOrderByName().stream()
                .map(this::convertToResponse)
                .toList();
    }

    private CustomerResponse convertToResponse(Customer customer) {
        return new CustomerResponse(customer.getId(), customer.getName(),
                customer.getEmail(), customer.getPhoneNumber());
    }
}