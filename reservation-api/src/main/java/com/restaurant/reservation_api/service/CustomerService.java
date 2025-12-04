package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.CreateCustomerRequest;
import com.restaurant.reservation_api.dto.response.CustomerResponse;
import com.restaurant.reservation_api.dto.response.ReservationResponse;
import com.restaurant.reservation_api.exception.ConflictException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.model.Customer;
import com.restaurant.reservation_api.model.Reservation;
import com.restaurant.reservation_api.repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class CustomerService {

    private final CustomerRepository customerRepository;

    @Autowired
    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    // 接收 DTO，返回 DTO（完全匹配 Controller！）
    public CustomerResponse createCustomer(CreateCustomerRequest request) {
        // Bean Validation 已在 Controller 层处理，这里只需要处理业务逻辑

        // 检查邮箱是否已存在
        if (customerRepository.existsByEmail(request.email())) {
            throw new ConflictException("Email already exists: " + request.email());
        }

        // 检查电话是否已存在（可选）
        if (customerRepository.existsByPhone(request.phone())) {
            throw new ConflictException("Phone number already exists: " + request.phone());
        }

        Customer customer = new Customer();
        customer.setName(request.name());
        customer.setEmail(request.email());
        customer.setPhone(request.phone());

        Customer saved = customerRepository.save(customer);

        return new CustomerResponse(
                saved.getId(),
                saved.getName(),
                saved.getEmail(),
                saved.getPhone());
    }

    public CustomerResponse getCustomerById(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + id));

        return new CustomerResponse(
                customer.getId(),
                customer.getName(),
                customer.getEmail(),
                customer.getPhone());
    }

    public List<ReservationResponse> getReservationsByCustomer(Long customerId) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + customerId));

        return customer.getReservations().stream().map(r -> {
            var table = r.getTable();
            if (table == null) {
                throw new IllegalStateException("Reservation " + r.getId() + " has no table assigned");
            }
            return new ReservationResponse(
                    r.getId(),
                    r.getDate(),
                    r.getStartTime(),
                    r.getEndTime(),
                    r.getGuestCount(),
                    r.getStatus(),
                    table.getId(),
                    table.getTableNumber(),
                    table.getCapacity(),
                    customer.getId(),
                    customer.getName(),
                    customer.getPhone());
        }).collect(Collectors.toList());
    }
}