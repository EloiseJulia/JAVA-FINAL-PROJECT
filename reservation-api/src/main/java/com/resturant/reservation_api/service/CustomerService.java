package com.resturant.reservation_api.service;

import com.resturant.reservation_api.dto.request.CreateCustomerRequest;
import com.resturant.reservation_api.dto.request.UpdateCustomerRequest;
import com.resturant.reservation_api.dto.response.CustomerResponse;
import com.resturant.reservation_api.exception.ConflictException;
import com.resturant.reservation_api.exception.ResourceNotFoundException;
import com.resturant.reservation_api.model.Customer;
import com.resturant.reservation_api.model.Reservation;
import com.resturant.reservation_api.model.enums.ReservationStatus;
import com.resturant.reservation_api.repository.CustomerRepository;
import com.resturant.reservation_api.repository.ReservationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 客户管理服务
 */
@Service
@Transactional
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final ReservationRepository reservationRepository;

    public CustomerService(CustomerRepository customerRepository,
                           ReservationRepository reservationRepository) {
        this.customerRepository = customerRepository;
        this.reservationRepository = reservationRepository;
    }

    /**
     * 创建客户
     */
    public CustomerResponse createCustomer(CreateCustomerRequest request) {
        // 检查邮箱是否已存在
        if (customerRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new ConflictException("Customer with email '" + request.getEmail() + "' already exists");
        }

        // 检查手机号是否已存在
        if (customerRepository.findByPhone(request.getPhone()).isPresent()) {
            throw new ConflictException("Customer with phone '" + request.getPhone() + "' already exists");
        }

        Customer customer = new Customer();
        customer.setName(request.getName());
        customer.setPhone(request.getPhone());
        customer.setEmail(request.getEmail());

        Customer saved = customerRepository.save(customer);
        return toResponse(saved);
    }

    /**
     * 根据ID获取客户
     */
    @Transactional(readOnly = true)
    public CustomerResponse getCustomerById(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", id));
        return toResponse(customer);
    }

    /**
     * 根据邮箱获取客户
     */
    @Transactional(readOnly = true)
    public CustomerResponse getCustomerByEmail(String email) {
        Customer customer = customerRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", "email", email));
        return toResponse(customer);
    }

    /**
     * 根据手机号获取客户
     */
    @Transactional(readOnly = true)
    public CustomerResponse getCustomerByPhone(String phone) {
        Customer customer = customerRepository.findByPhone(phone)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", "phone", phone));
        return toResponse(customer);
    }

    /**
     * 获取所有客户
     */
    @Transactional(readOnly = true)
    public List<CustomerResponse> getAllCustomers() {
        List<Customer> customers = customerRepository.findAll();
        return customers.stream().map(this::toResponse).collect(Collectors.toList());
    }

    /**
     * 根据名称搜索客户
     */
    @Transactional(readOnly = true)
    public List<CustomerResponse> searchCustomers(String name) {
        List<Customer> customers = customerRepository.findByNameContaining(name);
        return customers.stream().map(this::toResponse).collect(Collectors.toList());
    }

    /**
     * 更新客户信息
     */
    public CustomerResponse updateCustomer(Long id, UpdateCustomerRequest request) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", id));

        // 检查邮箱是否与其他客户冲突
        if (request.getEmail() != null && !request.getEmail().equals(customer.getEmail())) {
            if (customerRepository.findByEmail(request.getEmail()).isPresent()) {
                throw new ConflictException("Customer with email '" + request.getEmail() + "' already exists");
            }
            customer.setEmail(request.getEmail());
        }

        // 检查手机号是否与其他客户冲突
        if (request.getPhone() != null && !request.getPhone().equals(customer.getPhone())) {
            if (customerRepository.findByPhone(request.getPhone()).isPresent()) {
                throw new ConflictException("Customer with phone '" + request.getPhone() + "' already exists");
            }
            customer.setPhone(request.getPhone());
        }

        if (request.getName() != null) {
            customer.setName(request.getName());
        }

        Customer updated = customerRepository.save(customer);
        return toResponse(updated);
    }

    /**
     * 删除客户
     */
    public void deleteCustomer(Long id) {
        if (!customerRepository.existsById(id)) {
            throw new ResourceNotFoundException("Customer", id);
        }

        // 检查是否有活跃的预订
        List<Reservation> activeReservations = reservationRepository.findByCustomerId(id).stream()
                .filter(r -> r.getStatus() == ReservationStatus.PENDING || 
                            r.getStatus() == ReservationStatus.CONFIRMED)
                .collect(Collectors.toList());

        if (!activeReservations.isEmpty()) {
            throw new ConflictException(
                    "Cannot delete customer with active reservations. Please cancel all reservations first.");
        }

        customerRepository.deleteById(id);
    }

    /**
     * 转换为响应DTO
     */
    private CustomerResponse toResponse(Customer customer) {
        List<Reservation> reservations = reservationRepository.findByCustomerId(customer.getId());
        
        long activeCount = reservations.stream()
                .filter(r -> r.getStatus() == ReservationStatus.PENDING || 
                            r.getStatus() == ReservationStatus.CONFIRMED)
                .count();
        
        return new CustomerResponse(
                customer.getId(),
                customer.getName(),
                customer.getPhone(),
                customer.getEmail(),
                (int) activeCount,
                reservations.size()
        );
    }
}
