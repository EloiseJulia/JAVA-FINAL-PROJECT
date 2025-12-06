package com.restaurant.restaurant_api.controller;

import com.restaurant.restaurant_api.dto.request.CreateCustomerRequest;
import com.restaurant.restaurant_api.dto.response.CustomerResponse;
import com.restaurant.restaurant_api.model.Customer;
import com.restaurant.restaurant_api.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    // 创建新客户
    @PostMapping
    public CustomerResponse createCustomer(@Valid @RequestBody CreateCustomerRequest request) {
        Customer c = new Customer();
        c.setName(request.getName());
        c.setPhone(request.getPhone());
        c.setEmail(request.getEmail());

        return toResponseDTO(customerService.register(c));
    }

    // 查询所有客户
    @GetMapping
    public List<CustomerResponse> getAllCustomers() {
        return customerService.findAll().stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    // 查询单个客户
    @GetMapping("/{id}")
    public CustomerResponse getCustomer(@PathVariable Long id) {
        return toResponseDTO(customerService.findById(id));
    }

    // DTO 转换
    private CustomerResponse toResponseDTO(Customer c) {
        CustomerResponse dto = new CustomerResponse();
        dto.setId(c.getId());
        dto.setName(c.getName());
        dto.setPhone(c.getPhone());
        dto.setEmail(c.getEmail());
        return dto;
    }
}
