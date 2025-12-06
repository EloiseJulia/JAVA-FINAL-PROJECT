package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.CreateCustomerRequest;
import com.restaurant.reservation_api.entity.Customer;
import com.restaurant.reservation_api.exception.DuplicateResourceException;
import com.restaurant.reservation_api.repository.CustomerRepository;
import org.junit.jupiter.api.BeforeEach;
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
    
    private CreateCustomerRequest request;
    
    @BeforeEach
    void setUp() {
        request = new CreateCustomerRequest(
            "Jane", "Smith", "jane@example.com", "0987654321"
        );
    }
    
    @Test
    void testCreateCustomer_Success() {
        when(customerRepository.findByEmail("jane@example.com")).thenReturn(Optional.empty());
        when(customerRepository.save(any(Customer.class))).thenAnswer(invocation -> {
            Customer c = invocation.getArgument(0);
            c.setId(1L);
            return c;
        });
        
        var result = customerService.createCustomer(request);
        
        assertNotNull(result);
        assertEquals("Jane", result.firstName());
        assertEquals("Smith", result.lastName());
        assertEquals("jane@example.com", result.email());
        verify(customerRepository, times(1)).save(any(Customer.class));
    }
    
    @Test
    void testCreateCustomer_DuplicateEmail() {
        Customer existingCustomer = new Customer();
        existingCustomer.setEmail("jane@example.com");
        
        when(customerRepository.findByEmail("jane@example.com"))
            .thenReturn(Optional.of(existingCustomer));
        
        assertThrows(DuplicateResourceException.class, () -> {
            customerService.createCustomer(request);
        });
        
        verify(customerRepository, never()).save(any());
    }
    
    @Test
    void testGetCustomerById_Success() {
        Customer customer = new Customer("Jane", "Smith", "jane@example.com", "0987654321");
        customer.setId(1L);
        
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        
        var result = customerService.getCustomerById(1L);
        
        assertNotNull(result);
        assertEquals(1L, result.id());
        assertEquals("Jane", result.firstName());
    }
    
    @Test
    void testGetCustomerById_NotFound() {
        when(customerRepository.findById(1L)).thenReturn(Optional.empty());
        
        assertThrows(com.restaurant.reservation_api.exception.ResourceNotFoundException.class, () -> {
            customerService.getCustomerById(1L);
        });
    }
}

