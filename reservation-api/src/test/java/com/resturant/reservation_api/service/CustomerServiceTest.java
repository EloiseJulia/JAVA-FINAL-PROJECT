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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private ReservationRepository reservationRepository;

    @InjectMocks
    private CustomerService customerService;

    private Customer customer;
    private CreateCustomerRequest createRequest;
    private UpdateCustomerRequest updateRequest;

    @BeforeEach
    void setUp() {
        customer = new Customer();
        customer.setId(1L);
        customer.setName("John Doe");
        customer.setEmail("john.doe@example.com");
        customer.setPhone("+1-555-123-4567");

        createRequest = new CreateCustomerRequest();
        createRequest.setName("Jane Smith");
        createRequest.setEmail("jane.smith@example.com");
        createRequest.setPhone("+1-555-987-6543");

        updateRequest = new UpdateCustomerRequest();
        updateRequest.setName("John Smith");
        updateRequest.setEmail("john.smith@example.com");
        updateRequest.setPhone("+1-555-111-2222");
    }

    @Test
    void createCustomer_Success() {
        // Given
        when(customerRepository.findByEmail(anyString())).thenReturn(Optional.empty());
        when(customerRepository.findByPhone(anyString())).thenReturn(Optional.empty());
        when(customerRepository.save(any(Customer.class))).thenReturn(customer);

        // When
        CustomerResponse response = customerService.createCustomer(createRequest);

        // Then
        assertNotNull(response);
        assertEquals(customer.getId(), response.getId());
        assertEquals(customer.getName(), response.getName());
        assertEquals(customer.getEmail(), response.getEmail());
        assertEquals(customer.getPhone(), response.getPhone());

        verify(customerRepository).findByEmail(createRequest.getEmail());
        verify(customerRepository).findByPhone(createRequest.getPhone());
        verify(customerRepository).save(any(Customer.class));
    }

    @Test
    void createCustomer_EmailAlreadyExists_ThrowsConflictException() {
        // Given
        when(customerRepository.findByEmail(anyString())).thenReturn(Optional.of(customer));

        // When & Then
        ConflictException exception = assertThrows(ConflictException.class, () -> {
            customerService.createCustomer(createRequest);
        });

        assertTrue(exception.getMessage().contains("already exists"));
        verify(customerRepository).findByEmail(createRequest.getEmail());
        verify(customerRepository, never()).save(any(Customer.class));
    }

    @Test
    void getCustomerById_CustomerExists_ReturnsCustomerResponse() {
        // Given
        when(customerRepository.findById(anyLong())).thenReturn(Optional.of(customer));
        when(reservationRepository.findByCustomerId(anyLong())).thenReturn(Arrays.asList());

        // When
        CustomerResponse response = customerService.getCustomerById(1L);

        // Then
        assertNotNull(response);
        assertEquals(customer.getId(), response.getId());
        assertEquals(customer.getName(), response.getName());
        assertEquals(customer.getEmail(), response.getEmail());
        assertEquals(customer.getPhone(), response.getPhone());

        verify(customerRepository).findById(1L);
        verify(reservationRepository).findByCustomerId(1L);
    }

    @Test
    void getCustomerById_CustomerNotFound_ThrowsResourceNotFoundException() {
        // Given
        when(customerRepository.findById(anyLong())).thenReturn(Optional.empty());

        // When & Then
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
            customerService.getCustomerById(1L);
        });

        assertTrue(exception.getMessage().contains("Customer"));
        verify(customerRepository).findById(1L);
    }

    @Test
    void updateCustomer_Success() {
        // Given
        Customer updatedCustomer = new Customer();
        updatedCustomer.setId(1L);
        updatedCustomer.setName("John Smith");
        updatedCustomer.setEmail("john.smith@example.com");
        updatedCustomer.setPhone("+1-555-111-2222");

        when(customerRepository.findById(anyLong())).thenReturn(Optional.of(customer));
        when(customerRepository.findByEmail(anyString())).thenReturn(Optional.empty());
        when(customerRepository.findByPhone(anyString())).thenReturn(Optional.empty());
        when(customerRepository.save(any(Customer.class))).thenReturn(updatedCustomer);
        when(reservationRepository.findByCustomerId(anyLong())).thenReturn(Arrays.asList());

        // When
        CustomerResponse response = customerService.updateCustomer(1L, updateRequest);

        // Then
        assertNotNull(response);
        assertEquals(updatedCustomer.getId(), response.getId());
        assertEquals(updatedCustomer.getName(), response.getName());
        assertEquals(updatedCustomer.getEmail(), response.getEmail());
        assertEquals(updatedCustomer.getPhone(), response.getPhone());

        verify(customerRepository).findById(1L);
        verify(customerRepository).findByEmail(updateRequest.getEmail());
        verify(customerRepository).findByPhone(updateRequest.getPhone());
        verify(customerRepository).save(any(Customer.class));
    }

    @Test
    void deleteCustomer_NoActiveReservations_DeletesSuccessfully() {
        // Given
        when(customerRepository.existsById(anyLong())).thenReturn(true);
        
        Reservation completedReservation = new Reservation();
        completedReservation.setStatus(ReservationStatus.COMPLETED);
        
        when(reservationRepository.findByCustomerId(anyLong()))
                .thenReturn(Arrays.asList(completedReservation));

        // When
        customerService.deleteCustomer(1L);

        // Then
        verify(customerRepository).existsById(1L);
        verify(reservationRepository).findByCustomerId(1L);
        verify(customerRepository).deleteById(1L);
    }

    @Test
    void deleteCustomer_HasActiveReservations_ThrowsConflictException() {
        // Given
        when(customerRepository.existsById(anyLong())).thenReturn(true);
        
        Reservation pendingReservation = new Reservation();
        pendingReservation.setStatus(ReservationStatus.PENDING);
        
        when(reservationRepository.findByCustomerId(anyLong()))
                .thenReturn(Arrays.asList(pendingReservation));

        // When & Then
        ConflictException exception = assertThrows(ConflictException.class, () -> {
            customerService.deleteCustomer(1L);
        });

        assertTrue(exception.getMessage().contains("active reservations"));
        verify(customerRepository).existsById(1L);
        verify(reservationRepository).findByCustomerId(1L);
        verify(customerRepository, never()).deleteById(anyLong());
    }
}