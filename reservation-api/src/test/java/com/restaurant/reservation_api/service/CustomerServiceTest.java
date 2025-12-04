package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.CreateCustomerRequest;
import com.restaurant.reservation_api.dto.response.CustomerResponse;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.model.Customer;
import com.restaurant.reservation_api.repository.CustomerRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private CustomerService customerService;

    @Test
    void createCustomer_Success() {
        // Arrange
        CreateCustomerRequest request = new CreateCustomerRequest(
                "John Doe", "john@example.com", "1234567890");

        Customer customer = new Customer();
        customer.setId(1L);
        customer.setName(request.name());
        customer.setEmail(request.email());
        customer.setPhone(request.phone());

        when(customerRepository.save(any())).thenReturn(customer);

        // Act
        CustomerResponse result = customerService.createCustomer(request);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.id());
        assertEquals("John Doe", result.name());
        assertEquals("john@example.com", result.email());
        verify(customerRepository, times(1)).save(any());
    }

    @Test
    void getCustomerById_Success() {
        // Arrange
        Customer customer = new Customer();
        customer.setId(1L);
        customer.setName("John Doe");
        customer.setEmail("john@example.com");
        customer.setPhone("1234567890");

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));

        // Act
        CustomerResponse result = customerService.getCustomerById(1L);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.id());
        assertEquals("John Doe", result.name());
        assertEquals("john@example.com", result.email());
    }

    @Test
    void getCustomerById_NotFound() {
        // Arrange
        when(customerRepository.findById(1L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class,
                () -> customerService.getCustomerById(1L));
    }
}