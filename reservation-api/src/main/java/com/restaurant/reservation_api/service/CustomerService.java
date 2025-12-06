package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.CustomerRequestDto;
import com.restaurant.reservation_api.dto.response.CustomerResponseDto;
import com.restaurant.reservation_api.dto.response.ReservationResponseDto;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.model.Customer;
import com.restaurant.reservation_api.repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomerService {

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private ReservationService reservationService; // 👈 注入 ReservationService

    public CustomerResponseDto createCustomer(CustomerRequestDto dto) {
        Customer customer = new Customer();
        customer.setName(dto.getName());
        customer.setEmail(dto.getEmail());
        customer = customerRepository.save(customer);
        return mapToResponseDto(customer);
    }

    public CustomerResponseDto getCustomerById(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + id));
        return mapToResponseDto(customer);
    }

    // ✅ 新增：获取客户的预约历史
    public List<ReservationResponseDto> getReservationHistory(Long customerId) {
        // 先验证客户是否存在（可选，ReservationService 也会校验）
        if (!customerRepository.existsById(customerId)) {
            throw new ResourceNotFoundException("Customer not found with ID: " + customerId);
        }
        // 委托给 ReservationService 处理
        return reservationService.getReservationsByCustomerId(customerId);
    }

    private CustomerResponseDto mapToResponseDto(Customer customer) {
        CustomerResponseDto response = new CustomerResponseDto();
        response.setId(customer.getId());
        response.setName(customer.getName());
        response.setEmail(customer.getEmail());
        return response;
    }
}