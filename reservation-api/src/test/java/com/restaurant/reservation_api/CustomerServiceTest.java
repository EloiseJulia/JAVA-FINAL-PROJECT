package com.restaurant.reservation_api;

import com.restaurant.reservation_api.dto.request.CreateCustomerRequest;
import com.restaurant.reservation_api.dto.response.CustomerResponse;
import com.restaurant.reservation_api.exception.BusinessException;
import com.restaurant.reservation_api.exception.ConflictException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.model.Customer;
import com.restaurant.reservation_api.repository.CustomerRepository;
import com.restaurant.reservation_api.service.CustomerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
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

    private Customer customer1;
    private Customer customer2;
    private CreateCustomerRequest validRequest;
    private CreateCustomerRequest invalidRequest;
    private CreateCustomerRequest duplicateEmailRequest;

    @BeforeEach
    void setUp() {
        // Initialize test data
        customer1 = new Customer();
        customer1.setId(1L);
        customer1.setFullName("John Doe");
        customer1.setEmail("john.doe@example.com");
        customer1.setPhone("+1234567890");

        customer2 = new Customer();
        customer2.setId(2L);
        customer2.setFullName("Jane Smith");
        customer2.setEmail("jane.smith@example.com");
        customer2.setPhone("+9876543210");

        validRequest = new CreateCustomerRequest(
                "Alice Johnson",
                "alice.johnson@example.com",
                "+1122334455");

        invalidRequest = new CreateCustomerRequest(
                "", // Empty full name
                "invalid@example.com",
                "+1133557799");

        duplicateEmailRequest = new CreateCustomerRequest(
                "Bob Wilson",
                "john.doe@example.com", // Duplicate email
                "+1223344556");
    }

    @Test
    void registerCustomer_Success() {
        // Arrange
        Customer newCustomer = new Customer();
        newCustomer.setId(3L);
        newCustomer.setFullName(validRequest.fullName());
        newCustomer.setEmail(validRequest.email());
        newCustomer.setPhone(validRequest.phone());

        when(customerRepository.existsByEmail(validRequest.email())).thenReturn(false);
        when(customerRepository.save(any(Customer.class))).thenReturn(newCustomer);

        // Act
        CustomerResponse response = customerService.registerCustomer(validRequest);

        // Assert
        assertNotNull(response);
        assertEquals(3L, response.id());
        assertEquals("Alice Johnson", response.fullName());
        assertEquals("alice.johnson@example.com", response.email());
        assertEquals("+1122334455", response.phone());

        verify(customerRepository, times(1)).existsByEmail(validRequest.email());
        verify(customerRepository, times(1)).save(any(Customer.class));
    }

    @Test
    void registerCustomer_EmailAlreadyExists_ThrowsConflictException() {
        // Arrange
        when(customerRepository.existsByEmail(duplicateEmailRequest.email())).thenReturn(true);

        // Act & Assert
        ConflictException exception = assertThrows(
                ConflictException.class,
                () -> customerService.registerCustomer(duplicateEmailRequest));

        assertEquals("Customer with this email already exists", exception.getMessage());
        verify(customerRepository, times(1)).existsByEmail(duplicateEmailRequest.email());
        verify(customerRepository, never()).save(any(Customer.class));
    }

    @Test
    void registerCustomer_EmptyFullName_ThrowsBusinessException() {
        // Arrange
        when(customerRepository.existsByEmail(invalidRequest.email())).thenReturn(false);

        // Act & Assert
        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> customerService.registerCustomer(invalidRequest));

        assertEquals("Full name is required", exception.getMessage());
        verify(customerRepository, times(1)).existsByEmail(invalidRequest.email());
    }

    @Test
    void registerCustomer_EmptyEmail_ThrowsBusinessException() {
        // Arrange
        CreateCustomerRequest emptyEmailRequest = new CreateCustomerRequest(
                "Test User",
                "", // Empty email
                "+1234567890");

        // Act & Assert
        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> customerService.registerCustomer(emptyEmailRequest));

        assertEquals("Email is required", exception.getMessage());
    }

    @Test
    void getCustomerById_Success() {
        // Arrange
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer1));

        // Act
        CustomerResponse response = customerService.getCustomerById(1L);

        // Assert
        assertNotNull(response);
        assertEquals(1L, response.id());
        assertEquals("John Doe", response.fullName());
        assertEquals("john.doe@example.com", response.email());
        assertEquals("+1234567890", response.phone());

        verify(customerRepository, times(1)).findById(1L);
    }

    @Test
    void getCustomerById_CustomerNotFound_ThrowsResourceNotFoundException() {
        // Arrange
        when(customerRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> customerService.getCustomerById(99L));

        assertEquals("Customer not found with id: 99", exception.getMessage());
        verify(customerRepository, times(1)).findById(99L);
    }

    @Test
    void updateCustomer_Success() {
        // Arrange
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer1));
        when(customerRepository.existsByEmail("new.email@example.com")).thenReturn(false);

        Customer updatedCustomer = new Customer();
        updatedCustomer.setId(1L);
        updatedCustomer.setFullName("John D. Updated");
        updatedCustomer.setEmail("new.email@example.com");
        updatedCustomer.setPhone("+1234567891");

        when(customerRepository.save(any(Customer.class))).thenReturn(updatedCustomer);

        CreateCustomerRequest updateRequest = new CreateCustomerRequest(
                "John D. Updated",
                "new.email@example.com",
                "+1234567891");

        // Act
        CustomerResponse response = customerService.updateCustomer(1L, updateRequest);

        // Assert
        assertNotNull(response);
        assertEquals(1L, response.id());
        assertEquals("John D. Updated", response.fullName());
        assertEquals("new.email@example.com", response.email());
        assertEquals("+1234567891", response.phone());

        verify(customerRepository, times(1)).findById(1L);
        verify(customerRepository, times(1)).existsByEmail("new.email@example.com");
        verify(customerRepository, times(1)).save(any(Customer.class));
    }

    @Test
    void updateCustomer_EmailAlreadyUsedByAnotherCustomer_ThrowsConflictException() {
        // Arrange
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer1));
        when(customerRepository.existsByEmail("jane.smith@example.com")).thenReturn(true);

        CreateCustomerRequest updateRequest = new CreateCustomerRequest(
                "John Doe",
                "jane.smith@example.com", // Email used by another customer
                "+1234567890");

        // Act & Assert
        ConflictException exception = assertThrows(
                ConflictException.class,
                () -> customerService.updateCustomer(1L, updateRequest));

        assertEquals("Email already in use by another customer", exception.getMessage());
        verify(customerRepository, times(1)).findById(1L);
        verify(customerRepository, times(1)).existsByEmail("jane.smith@example.com");
        verify(customerRepository, never()).save(any(Customer.class));
    }

    @Test
    void updateCustomer_SameEmail_ShouldNotThrowException() {
        // Arrange
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer1));
        // Note: When email is the same, we don't need to check if email exists

        Customer updatedCustomer = new Customer();
        updatedCustomer.setId(1L);
        updatedCustomer.setFullName("John Doe Updated");
        updatedCustomer.setEmail("john.doe@example.com"); // Same email
        updatedCustomer.setPhone("+1234567892");

        when(customerRepository.save(any(Customer.class))).thenReturn(updatedCustomer);

        CreateCustomerRequest updateRequest = new CreateCustomerRequest(
                "John Doe Updated",
                "john.doe@example.com", // Same email
                "+1234567892");

        // Act
        CustomerResponse response = customerService.updateCustomer(1L, updateRequest);

        // Assert
        assertNotNull(response);
        assertEquals(1L, response.id());
        assertEquals("John Doe Updated", response.fullName());
        assertEquals("john.doe@example.com", response.email());
        assertEquals("+1234567892", response.phone());

        // Verify: When email is the same, should not call existsByEmail
        verify(customerRepository, times(1)).findById(1L);
        verify(customerRepository, never()).existsByEmail(anyString());
        verify(customerRepository, times(1)).save(any(Customer.class));
    }

    @Test
    void deleteCustomer_Success() {
        // Arrange
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer1));
        // Mock no reservations
        customer1.setReservations(Collections.emptyList());
        doNothing().when(customerRepository).delete(customer1);

        // Act
        customerService.deleteCustomer(1L);

        // Assert
        verify(customerRepository, times(1)).findById(1L);
        verify(customerRepository, times(1)).delete(customer1);
    }

    @Test
    void deleteCustomer_CustomerHasReservations_ThrowsBusinessException() {
        // Arrange
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer1));
        // Mock having reservations
        customer1.setReservations(Collections.singletonList(new com.restaurant.reservation_api.model.Reservation()));

        // Act & Assert
        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> customerService.deleteCustomer(1L));

        assertEquals("Cannot delete customer with existing reservations", exception.getMessage());
        verify(customerRepository, times(1)).findById(1L);
        verify(customerRepository, never()).delete(any(Customer.class));
    }

    @Test
    void getAllCustomers_Success() {
        // Arrange
        List<Customer> customers = Arrays.asList(customer1, customer2);
        when(customerRepository.findAll()).thenReturn(customers);

        // Act
        List<CustomerResponse> responses = customerService.getAllCustomers();

        // Assert
        assertNotNull(responses);
        assertEquals(2, responses.size());

        CustomerResponse response1 = responses.get(0);
        assertEquals(1L, response1.id());
        assertEquals("John Doe", response1.fullName());
        assertEquals("john.doe@example.com", response1.email());
        assertEquals("+1234567890", response1.phone());

        CustomerResponse response2 = responses.get(1);
        assertEquals(2L, response2.id());
        assertEquals("Jane Smith", response2.fullName());
        assertEquals("jane.smith@example.com", response2.email());
        assertEquals("+9876543210", response2.phone());

        verify(customerRepository, times(1)).findAll();
    }

    @Test
    void getAllCustomers_EmptyList() {
        // Arrange
        when(customerRepository.findAll()).thenReturn(Collections.emptyList());

        // Act
        List<CustomerResponse> responses = customerService.getAllCustomers();

        // Assert
        assertNotNull(responses);
        assertTrue(responses.isEmpty());
        verify(customerRepository, times(1)).findAll();
    }

    @Test
    void registerCustomer_NullFullName_ThrowsBusinessException() {
        // Arrange
        CreateCustomerRequest nullNameRequest = new CreateCustomerRequest(
                null,
                "test@example.com",
                "+1234567890");

        when(customerRepository.existsByEmail("test@example.com")).thenReturn(false);

        // Act & Assert
        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> customerService.registerCustomer(nullNameRequest));

        assertEquals("Full name is required", exception.getMessage());
        verify(customerRepository, times(1)).existsByEmail("test@example.com");
    }

    @Test
    void registerCustomer_NullEmail_ThrowsBusinessException() {
        // Arrange
        CreateCustomerRequest nullEmailRequest = new CreateCustomerRequest(
                "Test User",
                null,
                "+1234567890");

        // Act & Assert
        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> customerService.registerCustomer(nullEmailRequest));

        assertEquals("Email is required", exception.getMessage());
    }
}