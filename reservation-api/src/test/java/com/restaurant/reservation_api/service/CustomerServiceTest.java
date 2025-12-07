package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.CreateCustomerRequest;
import com.restaurant.reservation_api.dto.response.CustomerResponse;
import com.restaurant.reservation_api.exception.ConflictException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.model.Customer;
import com.restaurant.reservation_api.repository.CustomerRepository;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.util.ResponseMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {
    
    @Mock
    private CustomerRepository customerRepository;
    
    @Mock
    private ReservationRepository reservationRepository;
    
    @Mock
    private ResponseMapper responseMapper;
    
    @InjectMocks
    private CustomerService customerService;
    
    private Customer customer;
    private CustomerResponse customerResponse;
    private CreateCustomerRequest createRequest;
    
    @BeforeEach
    void setUp() {
        customer = new Customer("John Doe", "john@example.com", "+1234567890");
        customer.setId(1L);
        
        customerResponse = CustomerResponse.builder()
            .id(1L)
            .name("John Doe")
            .email("john@example.com")
            .phone("+1234567890")
            .totalReservations(2)
            .build();
        
        createRequest = new CreateCustomerRequest();
        createRequest.setName("John Doe");
        createRequest.setEmail("john@example.com");
        createRequest.setPhone("+1234567890");
    }
    
    @Test
    void createCustomer_ShouldCreateCustomer_WhenEmailIsUnique() {
        // Arrange
        when(customerRepository.existsByEmail(anyString())).thenReturn(false);
        when(customerRepository.save(any(Customer.class))).thenReturn(customer);
        when(responseMapper.mapToCustomerResponse(any(Customer.class))).thenReturn(customerResponse);
        
        // Act
        CustomerResponse result = customerService.createCustomer(createRequest);
        
        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getEmail()).isEqualTo("john@example.com");
        
        verify(customerRepository).existsByEmail("john@example.com");
        verify(customerRepository).save(any(Customer.class));
        verify(responseMapper).mapToCustomerResponse(any(Customer.class));
    }
    
    @Test
    void createCustomer_ShouldThrowConflictException_WhenEmailAlreadyExists() {
        // Arrange
        when(customerRepository.existsByEmail(anyString())).thenReturn(true);
        
        // Act & Assert
        assertThatThrownBy(() -> customerService.createCustomer(createRequest))
            .isInstanceOf(ConflictException.class)
            .hasMessageContaining("Email address already registered");
        
        verify(customerRepository).existsByEmail("john@example.com");
        verify(customerRepository, never()).save(any(Customer.class));
    }
    
    @Test
    void getCustomerById_ShouldReturnCustomer_WhenCustomerExists() {
        // Arrange
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(responseMapper.mapToCustomerResponse(customer)).thenReturn(customerResponse);
        
        // Act
        CustomerResponse result = customerService.getCustomerById(1L);
        
        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        
        verify(customerRepository).findById(1L);
        verify(responseMapper).mapToCustomerResponse(customer);
    }
    
    @Test
    void getCustomerById_ShouldThrowNotFoundException_WhenCustomerNotExists() {
        // Arrange
        when(customerRepository.findById(99L)).thenReturn(Optional.empty());
        
        // Act & Assert
        assertThatThrownBy(() -> customerService.getCustomerById(99L))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessageContaining("Customer not found");
        
        verify(customerRepository).findById(99L);
        verify(responseMapper, never()).mapToCustomerResponse(any());
    }
    
    @Test
    void getAllCustomers_ShouldReturnAllCustomers() {
        // Arrange
        Customer customer2 = new Customer("Jane Smith", "jane@example.com", "+0987654321");
        customer2.setId(2L);
        
        CustomerResponse customerResponse2 = CustomerResponse.builder()
            .id(2L)
            .name("Jane Smith")
            .email("jane@example.com")
            .phone("+0987654321")
            .totalReservations(0)
            .build();
        
        List<Customer> customers = Arrays.asList(customer, customer2);
        List<CustomerResponse> expectedResponses = Arrays.asList(customerResponse, customerResponse2);
        
        when(customerRepository.findAll()).thenReturn(customers);
        when(responseMapper.mapToCustomerResponse(customer)).thenReturn(customerResponse);
        when(responseMapper.mapToCustomerResponse(customer2)).thenReturn(customerResponse2);
        
        // Act
        List<CustomerResponse> result = customerService.getAllCustomers();
        
        // Assert
        assertThat(result).hasSize(2);
        assertThat(result).extracting(CustomerResponse::getId)
            .containsExactly(1L, 2L);
        
        verify(customerRepository).findAll();
        verify(responseMapper, times(2)).mapToCustomerResponse(any(Customer.class));
    }
    
    @Test
    void customerExistsByEmail_ShouldReturnTrue_WhenEmailExists() {
        // Arrange
        when(customerRepository.existsByEmail("john@example.com")).thenReturn(true);
        
        // Act
        boolean result = customerService.customerExistsByEmail("john@example.com");
        
        // Assert
        assertThat(result).isTrue();
        verify(customerRepository).existsByEmail("john@example.com");
    }
    
    @Test
    void findCustomerByEmail_ShouldReturnCustomer_WhenEmailExists() {
        // Arrange
        when(customerRepository.findByEmail("john@example.com")).thenReturn(Optional.of(customer));
        
        // Act
        Optional<Customer> result = customerService.findCustomerByEmail("john@example.com");
        
        // Assert
        assertThat(result).isPresent();
        assertThat(result.get().getEmail()).isEqualTo("john@example.com");
        verify(customerRepository).findByEmail("john@example.com");
    }
    
    @Test
    void findCustomerByEmail_ShouldReturnEmpty_WhenEmailNotExists() {
        // Arrange
        when(customerRepository.findByEmail("unknown@example.com")).thenReturn(Optional.empty());
        
        // Act
        Optional<Customer> result = customerService.findCustomerByEmail("unknown@example.com");
        
        // Assert
        assertThat(result).isEmpty();
        verify(customerRepository).findByEmail("unknown@example.com");
    }
}