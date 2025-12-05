package com.restaurant.mapper;

import com.restaurant.dto.customer.CustomerRequestDTO;
import com.restaurant.dto.customer.CustomerResponseDTO;
import com.restaurant.model.Customer;

/**
 * Mapper for Customer entity and DTOs.
 */
public class CustomerMapper {
    /** Convert Customer entity → CustomerResponseDTO */
    public static CustomerResponseDTO toDTO(Customer customer) {
        if (customer == null)
            return null;
        CustomerResponseDTO dto = new CustomerResponseDTO();
        dto.setId(customer.getId());
        dto.setName(customer.getName());
        dto.setPhone(customer.getPhone());
        dto.setEmail(customer.getEmail());
        return dto;
    }

    /** Convert CustomerRequestDTO → Customer entity */
    public static Customer toEntity(CustomerRequestDTO dto) {
        if (dto == null)
            return null;
        Customer customer = new Customer();
        customer.setName(dto.getName());
        customer.setPhone(dto.getPhone());
        customer.setEmail(dto.getEmail());
        return customer;
    }
}
