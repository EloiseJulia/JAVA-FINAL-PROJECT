package com.restaurant.controller;

import com.restaurant.dto.customer.CustomerRequestDTO;
import com.restaurant.dto.customer.CustomerResponseDTO;
import com.restaurant.mapper.CustomerMapper;
import com.restaurant.model.Customer;
import com.restaurant.service.CustomerService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/customers")
public class CustomerController {
    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    /**
     * Create a new customer
     * POST /customers
     */
    @PostMapping
    public ResponseEntity<CustomerResponseDTO> createCustomer(@RequestBody CustomerRequestDTO request) {
        Customer customer = CustomerMapper.toEntity(request);
        Customer saved = customerService.createCustomer(customer);
        return ResponseEntity.ok(CustomerMapper.toDTO(saved));
    }

    /**
     * Get all customers
     * GET /customers
     */
    @GetMapping
    public ResponseEntity<List<CustomerResponseDTO>> getAllCustomers() {
        List<CustomerResponseDTO> result = customerService.getAllCustomers()
                .stream()
                .map(CustomerMapper::toDTO)
                .collect(Collectors.toList());

        return ResponseEntity.ok(result);
    }

    /**
     * Get a single customer by ID
     * GET /customers/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponseDTO> getCustomer(@PathVariable Long id) {
        Customer customer = customerService.getCustomerById(id);
        return ResponseEntity.ok(CustomerMapper.toDTO(customer));
    }

    /**
     * Update customer info
     * PUT /customers/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<CustomerResponseDTO> updateCustomer(
            @PathVariable Long id,
            @RequestBody CustomerRequestDTO request) {

        Customer updatedEntity = CustomerMapper.toEntity(request);
        Customer updated = customerService.updateCustomer(id, updatedEntity);
        return ResponseEntity.ok(CustomerMapper.toDTO(updated));
    }

    /**
     * Delete customer
     * DELETE /customers/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCustomer(@PathVariable Long id) {
        customerService.deleteCustomer(id);
        return ResponseEntity.noContent().build();
    }
}
