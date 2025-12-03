package com.restaurant.reservation.service;

import com.restaurant.reservation.exception.ResourceConflictException;
import com.restaurant.reservation.dto.CustomerRequest;
import com.restaurant.reservation.dto.CustomerResponse;
import com.restaurant.reservation.dto.ReservationResponse;
import com.restaurant.reservation.entity.Customer;
import com.restaurant.reservation.entity.Reservation;
import com.restaurant.reservation.exception.ResourceNotFoundException;
import com.restaurant.reservation.repository.CustomerRepository;
import com.restaurant.reservation.repository.ReservationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final ReservationRepository reservationRepository; // 需要查询历史订单

    // 构造器注入
    public CustomerService(
            CustomerRepository customerRepository,
            ReservationRepository reservationRepository) {
        this.customerRepository = customerRepository;
        this.reservationRepository = reservationRepository;
    }

    // -----------------------------------------------------------------
    // 1. 注册顾客 (CREATE)
    // -----------------------------------------------------------------
    @Transactional
    public CustomerResponse registerCustomer(CustomerRequest request) {
        // 业务规则：邮箱唯一性检查
        validateUniqueEmail(request.getEmail());

        Customer customer = convertToEntity(request);
        Customer savedCustomer = customerRepository.save(customer);

        return convertToResponse(savedCustomer);
    }

    // -----------------------------------------------------------------
    // 2. 获取单个顾客详情 (READ - By ID) ⭐️ 修复 2.3 404 错误
    // -----------------------------------------------------------------
    @Transactional(readOnly = true)
    public CustomerResponse getCustomerById(Long customerId) {
        // 业务规则：如果顾客不存在，抛出 404 异常
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", customerId));

        return convertToResponse(customer);
    }

    // -----------------------------------------------------------------
    // 3. 获取顾客历史订单 (READ)
    // -----------------------------------------------------------------
    @Transactional(readOnly = true)
    public List<ReservationResponse> getCustomerReservations(Long customerId) {
        // 业务规则：先确认顾客是否存在 (如果不存在会抛出 404)
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", customerId));

        // 调用 Repository 查询，并按时间倒序排列
        List<Reservation> reservations = reservationRepository.findByCustomerIdOrderByReservationDateDesc(customerId);

        // DTO 转换
        return reservations.stream()
                .map(ReservationResponse::new)
                .collect(Collectors.toList());
    }

    // -----------------------------------------------------------------
    // 辅助方法 (Clean Code 关键)
    // -----------------------------------------------------------------

    // 辅助方法 1: 验证邮箱唯一性
    private void validateUniqueEmail(String email) {
        Optional<Customer> existingCustomer = customerRepository.findByEmail(email);
        if (existingCustomer.isPresent()) {
            // 修正：抛出 ResourceConflictException (返回 409 Conflict)
            throw new ResourceConflictException("Email already registered: " + email);
        }
    }

    // 辅助方法 2: DTO -> Entity 转换
    private Customer convertToEntity(CustomerRequest request) {
        Customer customer = new Customer();
        customer.setFirstName(request.getFirstName());
        customer.setLastName(request.getLastName());
        customer.setEmail(request.getEmail());
        return customer;
    }

    // 辅助方法 3: Entity -> DTO 转换
    private CustomerResponse convertToResponse(Customer customer) {
        CustomerResponse response = new CustomerResponse();
        response.setId(customer.getId());
        response.setFirstName(customer.getFirstName());
        response.setLastName(customer.getLastName());
        response.setEmail(customer.getEmail());
        return response;
    }
}