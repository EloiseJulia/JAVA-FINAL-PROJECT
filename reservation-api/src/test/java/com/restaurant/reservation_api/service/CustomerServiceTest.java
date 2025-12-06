package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.CustomerDTO;
import com.restaurant.reservation_api.dto.CustomerRequestDTO;
import com.restaurant.reservation_api.entity.Customer;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.repository.CustomerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private CustomerService customerService;

    private Customer testCustomer;
    private CustomerRequestDTO customerRequestDTO;

    @BeforeEach
    void setUp() {
        testCustomer = new Customer();
        testCustomer.setId(1L);
        testCustomer.setName("John Doe");
        testCustomer.setEmail("john.doe@example.com");
        testCustomer.setPhone("123-456-7890");

        customerRequestDTO = new CustomerRequestDTO();
        customerRequestDTO.setName("John Doe");
        customerRequestDTO.setEmail("john.doe@example.com");
        customerRequestDTO.setPhone("123-456-7890");
    }

    @Test
    void createCustomer_ShouldSaveCustomerAndReturnDTO() {
        when(customerRepository.save(any(Customer.class))).thenAnswer(invocation -> {
            Customer savedCustomer = invocation.getArgument(0);
            savedCustomer.setId(1L);
            return savedCustomer;
        });

        CustomerDTO result = customerService.createCustomer(customerRequestDTO);
        verify(customerRepository).save(any(Customer.class));
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getName()).isEqualTo("John Doe");
        assertThat(result.getEmail()).isEqualTo("john.doe@example.com");
        assertThat(result.getPhone()).isEqualTo("123-456-7890");
    }

    @Test
    void createCustomer_ShouldMapAllFieldsCorrectly() {
        ArgumentCaptor<Customer> customerCaptor = ArgumentCaptor.forClass(Customer.class);
        when(customerRepository.save(customerCaptor.capture())).thenAnswer(invocation -> {
            Customer savedCustomer = invocation.getArgument(0);
            savedCustomer.setId(1L);
            return savedCustomer;
        });

        CustomerDTO result = customerService.createCustomer(customerRequestDTO);

        Customer savedCustomer = customerCaptor.getValue();

        assertThat(savedCustomer.getName()).isEqualTo("John Doe");
        assertThat(savedCustomer.getEmail()).isEqualTo("john.doe@example.com");
        assertThat(savedCustomer.getPhone()).isEqualTo("123-456-7890");

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getName()).isEqualTo(savedCustomer.getName());
        assertThat(result.getEmail()).isEqualTo(savedCustomer.getEmail());
        assertThat(result.getPhone()).isEqualTo(savedCustomer.getPhone());
    }

    @Test
    void createCustomer_ShouldCallRepositorySaveExactlyOnce() {
        when(customerRepository.save(any(Customer.class))).thenReturn(testCustomer);

        customerService.createCustomer(customerRequestDTO);

        verify(customerRepository, times(1)).save(any(Customer.class));
    }

    @Test
    void createCustomer_ShouldHandleNullValuesInRequest() {
        CustomerRequestDTO requestWithNulls = new CustomerRequestDTO();
        
        when(customerRepository.save(any(Customer.class))).thenAnswer(invocation -> {
            Customer savedCustomer = invocation.getArgument(0);
            savedCustomer.setId(2L);
            return savedCustomer;
        });

        CustomerDTO result = customerService.createCustomer(requestWithNulls);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(2L);
        assertThat(result.getName()).isNull();
        assertThat(result.getEmail()).isNull();
        assertThat(result.getPhone()).isNull();
        verify(customerRepository).save(any(Customer.class));
    }

    @Test
    void getCustomerById_WhenCustomerExists_ShouldReturnCustomerDTO() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(testCustomer));

        CustomerDTO result = customerService.getCustomerById(1L);

        verify(customerRepository).findById(1L);
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getName()).isEqualTo("John Doe");
        assertThat(result.getEmail()).isEqualTo("john.doe@example.com");
        assertThat(result.getPhone()).isEqualTo("123-456-7890");
    }

    @Test
    void getCustomerById_WhenCustomerNotFound_ShouldThrowResourceNotFoundException() {
        when(customerRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> customerService.getCustomerById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Customer not found");
        
        verify(customerRepository).findById(99L);
    }

    @Test
    void getCustomerById_ShouldCallRepositoryExactlyOnce() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(testCustomer));

        customerService.getCustomerById(1L);

        verify(customerRepository, times(1)).findById(1L);
        verifyNoMoreInteractions(customerRepository);
    }

    @Test
    void getCustomerById_WhenCustomerHasNullValues_ShouldHandleGracefully() {
        Customer customerWithNulls = new Customer();
        customerWithNulls.setId(3L);
        
        when(customerRepository.findById(3L)).thenReturn(Optional.of(customerWithNulls));

        CustomerDTO result = customerService.getCustomerById(3L);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(3L);
        assertThat(result.getName()).isNull();
        assertThat(result.getEmail()).isNull();
        assertThat(result.getPhone()).isNull();
        verify(customerRepository).findById(3L);
    }

    @Test
    void mapToDTO_ShouldCorrectlyMapCustomerToDTO() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(testCustomer));
        
        CustomerDTO result = customerService.getCustomerById(1L);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(testCustomer.getId());
        assertThat(result.getName()).isEqualTo(testCustomer.getName());
        assertThat(result.getEmail()).isEqualTo(testCustomer.getEmail());
        assertThat(result.getPhone()).isEqualTo(testCustomer.getPhone());
    }

    @Test
    void mapToDTO_ShouldCreateNewDTOInstance() {
        when(customerRepository.save(any(Customer.class))).thenAnswer(invocation -> {
            Customer savedCustomer = invocation.getArgument(0);
            savedCustomer.setId(4L);
            savedCustomer.setName("Jane Smith");
            savedCustomer.setEmail("jane.smith@example.com");
            savedCustomer.setPhone("987-654-3210");
            return savedCustomer;
        });
        
        CustomerRequestDTO request = new CustomerRequestDTO();
        request.setName("Jane Smith");
        request.setEmail("jane.smith@example.com");
        request.setPhone("987-654-3210");
        
        CustomerDTO result = customerService.createCustomer(request);

        assertThat(result).isNotNull();
        assertThat(result).isInstanceOf(CustomerDTO.class);
        assertThat(result.getId()).isEqualTo(4L);
        assertThat(result.getName()).isEqualTo("Jane Smith");
        assertThat(result.getEmail()).isEqualTo("jane.smith@example.com");
        assertThat(result.getPhone()).isEqualTo("987-654-3210");
    }

    @Test
    void createAndRetrieveCustomer_ShouldWorkCorrectly() {
        CustomerRequestDTO createRequest = new CustomerRequestDTO();
        createRequest.setName("Alice Johnson");
        createRequest.setEmail("alice.johnson@example.com");
        createRequest.setPhone("555-123-4567");
        
        Customer savedCustomer = new Customer();
        savedCustomer.setId(5L);
        savedCustomer.setName("Alice Johnson");
        savedCustomer.setEmail("alice.johnson@example.com");
        savedCustomer.setPhone("555-123-4567");
        
        when(customerRepository.save(any(Customer.class))).thenReturn(savedCustomer);

        CustomerDTO created = customerService.createCustomer(createRequest);

        assertThat(created).isNotNull();
        assertThat(created.getId()).isEqualTo(5L);
        assertThat(created.getName()).isEqualTo("Alice Johnson");

        when(customerRepository.findById(5L)).thenReturn(Optional.of(savedCustomer));

        CustomerDTO retrieved = customerService.getCustomerById(5L);

        assertThat(retrieved).isNotNull();
        assertThat(retrieved.getId()).isEqualTo(created.getId());
        assertThat(retrieved.getName()).isEqualTo(created.getName());
        assertThat(retrieved.getEmail()).isEqualTo(created.getEmail());
        assertThat(retrieved.getPhone()).isEqualTo(created.getPhone());

        verify(customerRepository).save(any(Customer.class));
        verify(customerRepository).findById(5L);
    }

    @Test
    void createCustomer_ShouldHandleEmptyStrings() {
        CustomerRequestDTO requestWithEmptyStrings = new CustomerRequestDTO();
        requestWithEmptyStrings.setName("");
        requestWithEmptyStrings.setEmail("");
        requestWithEmptyStrings.setPhone("");
        
        when(customerRepository.save(any(Customer.class))).thenAnswer(invocation -> {
            Customer savedCustomer = invocation.getArgument(0);
            savedCustomer.setId(6L);
            return savedCustomer;
        });

        CustomerDTO result = customerService.createCustomer(requestWithEmptyStrings);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(6L);
        assertThat(result.getName()).isEmpty();
        assertThat(result.getEmail()).isEmpty();
        assertThat(result.getPhone()).isEmpty();
        verify(customerRepository).save(any(Customer.class));
    }

    @Test
    void createCustomer_ShouldHandleLongStrings() {
        String longName = "A".repeat(100);
        String longEmail = "test@" + "a".repeat(90) + ".com";
        String longPhone = "1".repeat(20);
        
        CustomerRequestDTO request = new CustomerRequestDTO();
        request.setName(longName);
        request.setEmail(longEmail);
        request.setPhone(longPhone);
        
        when(customerRepository.save(any(Customer.class))).thenAnswer(invocation -> {
            Customer savedCustomer = invocation.getArgument(0);
            savedCustomer.setId(7L);
            return savedCustomer;
        });

        CustomerDTO result = customerService.createCustomer(request);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(7L);
        assertThat(result.getName()).isEqualTo(longName);
        assertThat(result.getEmail()).isEqualTo(longEmail);
        assertThat(result.getPhone()).isEqualTo(longPhone);
        verify(customerRepository).save(any(Customer.class));
    }

    @Test
    void getCustomerById_WithNullId_ShouldThrowException() {
        when(customerRepository.findById(null)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> customerService.getCustomerById(null))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Customer not found");
        
        verify(customerRepository).findById(null);
    }
}