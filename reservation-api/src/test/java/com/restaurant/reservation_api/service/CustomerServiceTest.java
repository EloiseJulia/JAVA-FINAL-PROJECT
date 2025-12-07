package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.CreateCustomerRequest;
import com.restaurant.reservation_api.dto.response.CustomerResponse;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.model.Customer;
import com.restaurant.reservation_api.model.Reservation;
import com.restaurant.reservation_api.repository.CustomerRepository;
import com.restaurant.reservation_api.repository.ReservationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private ReservationRepository reservationRepository;

    @InjectMocks
    private CustomerService customerService;

    private Customer sample;

    @BeforeEach
    void setUp() {
        sample = new Customer("Bob", "bob@example.com", "+100000000");
        sample.setId(42L);
        sample.setCreatedAt(LocalDateTime.now());
        sample.setUpdatedAt(LocalDateTime.now());
    }

    @Test
    void createCustomer_returnsDto() {
        CreateCustomerRequest req = new CreateCustomerRequest("Bob", "bob@example.com", "+100000000");
        when(customerRepository.save(any(Customer.class))).thenAnswer(invocation -> {
            Customer c = invocation.getArgument(0);
            c.setId(42L);
            return c;
        });

        CustomerResponse resp = customerService.createCustomer(req);
        assertNotNull(resp);
        assertEquals(42L, resp.getId());
        assertEquals("Bob", resp.getName());
    }

    @Test
    void findById_mapsToDto() {
        when(customerRepository.findById(42L)).thenReturn(Optional.of(sample));
        when(reservationRepository.countByCustomerIdAndStatus(42L, Reservation.Status.PENDING)).thenReturn(1L);
        when(reservationRepository.countByCustomerIdAndStatus(42L, Reservation.Status.CONFIRMED)).thenReturn(2L);

        Optional<CustomerResponse> maybe = customerService.findById(42L);
        assertTrue(maybe.isPresent());
        CustomerResponse resp = maybe.get();
        assertEquals("bob@example.com", resp.getEmail());
        assertEquals(3, resp.getActiveReservationsCount());
    }

    @Test
    void updateCustomer_notFound_throws() {
        when(customerRepository.findById(999L)).thenReturn(Optional.empty());
        CreateCustomerRequest req = new CreateCustomerRequest("X", "x@example.com", "+1");
        assertThrows(ResourceNotFoundException.class, () -> customerService.updateCustomer(999L, req));
    }

    @Test
    void deleteCustomer_invokesRepository() {
        doNothing().when(customerRepository).deleteById(42L);
        customerService.deleteCustomer(42L);
        verify(customerRepository, times(1)).deleteById(42L);
    }

    @Test
    void findById_notFound_returnsEmpty() {
        when(customerRepository.findById(999L)).thenReturn(Optional.empty());

        Optional<CustomerResponse> result = customerService.findById(999L);
        assertTrue(result.isEmpty());
    }

    @Test
    void findByEmail_notFound_returnsEmpty() {
        when(customerRepository.findByEmail("notfound@example.com")).thenReturn(Optional.empty());

        Optional<CustomerResponse> result = customerService.findByEmail("notfound@example.com");
        assertTrue(result.isEmpty());
    }
}
