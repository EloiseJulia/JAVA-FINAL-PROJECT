package com.restaurant.mapper;

import com.restaurant.dto.customer.CustomerRequestDTO;
import com.restaurant.dto.customer.CustomerResponseDTO;
import com.restaurant.model.Customer;

/**
 * Mapper for Customer entity and DTOs.
 */
public class CustomerMapper {
    /** Convert Customer entity → CustomerResponseDTO */
    public static CustomerResponseDTO toDTO(Customer c) {
        if (c == null)
            return null;
        CustomerResponseDTO dto = new CustomerResponseDTO();
        dto.setId(c.getId());
        dto.setName(c.getName());
        dto.setPhone(c.getPhone());
        dto.setEmail(c.getEmail());
        return dto;
    }

    /** Convert CustomerRequestDTO → Customer entity */
    public static Customer toEntity(CustomerRequestDTO dto) {
        if (dto == null)
            return null;
        Customer c = new Customer();
        c.setName(dto.getName());
        c.setPhone(dto.getPhone());
        return c;
    }
}
