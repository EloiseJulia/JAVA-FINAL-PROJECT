package com.restaurant.service;

import com.restaurant.exception.ConflictException;
import com.restaurant.exception.ResourceNotFoundException;
import com.restaurant.model.Customer;
import com.restaurant.repository.CustomerRepository;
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
    void shouldCreateCustomerSuccessfully() {
        var request = new com.restaurant.dto.request.CreateCustomerRequest(
            "John Doe", "john@example.com", "1234567890"
        );
        
        when(customerRepository.findByEmail("john@example.com")).thenReturn(Optional.empty());
        when(customerRepository.save(any(Customer.class))).thenAnswer(invocation -> {
            Customer c = invocation.getArgument(0);
            c.setId(1L);
            return c;
        });
        
        var result = customerService.createCustomer(request);
        
        assertNotNull(result);
        assertEquals("John Doe", result.name());
        assertEquals("john@example.com", result.email());
        verify(customerRepository).save(any(Customer.class));
    }
    
    @Test
    void shouldThrowExceptionWhenEmailExists() {
        var request = new com.restaurant.dto.request.CreateCustomerRequest(
            "John Doe", "existing@example.com", "1234567890"
        );
        
        Customer existing = new Customer();
        existing.setEmail("existing@example.com");
        
        when(customerRepository.findByEmail("existing@example.com"))
            .thenReturn(Optional.of(existing));
        
        assertThrows(ConflictException.class, () -> {
            customerService.createCustomer(request);
        });
        
        verify(customerRepository, never()).save(any());
    }
    
    @Test
    void shouldGetCustomerByIdSuccessfully() {
        Customer customer = new Customer();
        customer.setId(1L);
        customer.setName("John Doe");
        customer.setEmail("john@example.com");
        customer.setPhone("1234567890");
        
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        
        var result = customerService.getCustomerById(1L);
        
        assertNotNull(result);
        assertEquals(1L, result.id());
        assertEquals("John Doe", result.name());
    }
    
    @Test
    void shouldThrowExceptionWhenCustomerNotFound() {
        when(customerRepository.findById(999L)).thenReturn(Optional.empty());
        
        assertThrows(ResourceNotFoundException.class, () -> {
            customerService.getCustomerById(999L);
        });
    }
}

