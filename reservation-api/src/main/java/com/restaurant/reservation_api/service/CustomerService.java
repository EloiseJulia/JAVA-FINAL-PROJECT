package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.CustomerRequest;
import com.restaurant.reservation_api.dto.response.CustomerResponse;
import com.restaurant.reservation_api.exception.ConflictException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.model.Customer;
import com.restaurant.reservation_api.repository.CustomerRepository;
import org.springframework.stereotype.Service;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public Customer getCustomerById(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + id));
    }

    // 注册新客户（管理员操作，普通用户注册应使用 AuthService.register()）
    public CustomerResponse registerCustomer(CustomerRequest request) {
        // 检查邮箱是否已被使用
        if (customerRepository.existsByEmail(request.getEmail())) {
            throw new ConflictException("Customer with this email already exists.");
        }

        // 创建客户实体并保存
        Customer customer = new Customer();
        mapRequestToEntity(request, customer);
        Customer savedCustomer = customerRepository.save(customer);

        return mapEntityToResponse(savedCustomer);
    }

    // 获取客户详细信息（权限检查在 Controller 层通过 @PreAuthorize 完成）
    public CustomerResponse getCustomerProfile(Long id) {
        Customer customer = getCustomerById(id);
        return mapEntityToResponse(customer);
    }

    private void mapRequestToEntity(CustomerRequest request, Customer customer) {
        customer.setFirstName(request.getFirstName());
        customer.setLastName(request.getLastName());
        customer.setEmail(request.getEmail());

        customer.setPhoneNumber(request.getPhoneNumber());
    }

    private CustomerResponse mapEntityToResponse(Customer customer) {
        CustomerResponse response = new CustomerResponse();
        response.setId(customer.getId());
        response.setFirstName(customer.getFirstName());
        response.setLastName(customer.getLastName());
        response.setEmail(customer.getEmail());

        response.setPhoneNumber(customer.getPhoneNumber());
        return response;
    }
}