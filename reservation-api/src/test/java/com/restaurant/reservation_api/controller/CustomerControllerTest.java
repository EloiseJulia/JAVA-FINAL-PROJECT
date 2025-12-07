package com.restaurant.reservation_api.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.restaurant.reservation_api.dto.request.CreateCustomerRequest;
import com.restaurant.reservation_api.dto.response.CustomerResponse;
import com.restaurant.reservation_api.service.CustomerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CustomerController.class)
class CustomerControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @MockBean
    private CustomerService customerService;
    
    private CustomerResponse customerResponse;
    private CreateCustomerRequest createRequest;
    
    @BeforeEach
    void setUp() {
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
    void createCustomer_ShouldReturnCreated_WhenValidRequest() throws Exception {
        // Arrange
        when(customerService.createCustomer(any(CreateCustomerRequest.class)))
            .thenReturn(customerResponse);
        
        // Act & Assert
        mockMvc.perform(post("/api/customers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createRequest)))
            .andExpect(status().isCreated())
            .andExpect(header().string("Location", "/api/customers/1"))
            .andExpect(jsonPath("$.id", is(1)))
            .andExpect(jsonPath("$.name", is("John Doe")))
            .andExpect(jsonPath("$.email", is("john@example.com")))
            .andExpect(jsonPath("$.phone", is("+1234567890")));
    }
    
    @Test
    void createCustomer_ShouldReturnBadRequest_WhenInvalidRequest() throws Exception {
        // Arrange
        CreateCustomerRequest invalidRequest = new CreateCustomerRequest();
        invalidRequest.setName(""); // Empty name
        invalidRequest.setEmail("invalid-email");
        invalidRequest.setPhone("123");
        
        // Act & Assert
        mockMvc.perform(post("/api/customers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.statusCode", is(400)))
            .andExpect(jsonPath("$.error", is("Validation Error")));
    }
    
    @Test
    void getCustomer_ShouldReturnCustomer_WhenExists() throws Exception {
        // Arrange
        when(customerService.getCustomerById(1L)).thenReturn(customerResponse);
        
        // Act & Assert
        mockMvc.perform(get("/api/customers/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id", is(1)))
            .andExpect(jsonPath("$.name", is("John Doe")))
            .andExpect(jsonPath("$.email", is("john@example.com")));
    }
    
    @Test
    void getAllCustomers_ShouldReturnAllCustomers() throws Exception {
        // Arrange
        CustomerResponse customer2 = CustomerResponse.builder()
            .id(2L)
            .name("Jane Smith")
            .email("jane@example.com")
            .phone("+0987654321")
            .totalReservations(0)
            .build();
        
        when(customerService.getAllCustomers())
            .thenReturn(Arrays.asList(customerResponse, customer2));
        
        // Act & Assert
        mockMvc.perform(get("/api/customers"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(2)))
            .andExpect(jsonPath("$[0].id", is(1)))
            .andExpect(jsonPath("$[0].name", is("John Doe")))
            .andExpect(jsonPath("$[1].id", is(2)))
            .andExpect(jsonPath("$[1].name", is("Jane Smith")));
    }
}