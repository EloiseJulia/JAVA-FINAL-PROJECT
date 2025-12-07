package com.restaurant.reservation_api.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.restaurant.reservation_api.dto.request.CreateReservationRequest;
import com.restaurant.reservation_api.dto.response.ReservationResponse;
import com.restaurant.reservation_api.service.ReservationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ReservationController.class)
class ReservationControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @MockBean
    private ReservationService reservationService;
    
    private ReservationResponse reservationResponse;
    private CreateReservationRequest createRequest;
    
    @BeforeEach
    void setUp() {
        createRequest = new CreateReservationRequest();
        createRequest.setCustomerId(1L);
        createRequest.setRestaurantId(1L);
        createRequest.setTableId(1L);
        createRequest.setDate(LocalDate.now().plusDays(1));
        createRequest.setTime(LocalTime.of(19, 0));
        createRequest.setNumberOfGuests(2);
        
        reservationResponse = ReservationResponse.builder()
            .id(1L)
            .date(createRequest.getDate())
            .time(createRequest.getTime())
            .numberOfGuests(2)
            .status("PENDING")
            .customerId(1L)
            .customerName("John Doe")
            .restaurantId(1L)
            .restaurantName("Test Restaurant")
            .tableId(1L)
            .tableNumber(101)
            .tableCapacity(4)
            .build();
    }
    
    @Test
    void createReservation_ShouldReturnCreated_WhenValidRequest() throws Exception {
        // Arrange
        when(reservationService.createReservation(any(CreateReservationRequest.class)))
            .thenReturn(reservationResponse);
        
        // Act & Assert
        mockMvc.perform(post("/api/reservations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createRequest)))
            .andExpect(status().isCreated())
            .andExpect(header().string("Location", "/api/reservations/1"))
            .andExpect(jsonPath("$.id", is(1)))
            .andExpect(jsonPath("$.numberOfGuests", is(2)))
            .andExpect(jsonPath("$.status", is("PENDING")));
    }
    
    @Test
    void getReservation_ShouldReturnReservation_WhenExists() throws Exception {
        // Arrange
        when(reservationService.getReservationById(1L)).thenReturn(reservationResponse);
        
        // Act & Assert
        mockMvc.perform(get("/api/reservations/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id", is(1)))
            .andExpect(jsonPath("$.customerName", is("John Doe")))
            .andExpect(jsonPath("$.restaurantName", is("Test Restaurant")));
    }
    
    @Test
    void getCustomerReservations_ShouldReturnReservations() throws Exception {
        // Arrange
        ReservationResponse reservation2 = ReservationResponse.builder()
            .id(2L)
            .date(LocalDate.now().plusDays(2))
            .time(LocalTime.of(20, 0))
            .numberOfGuests(4)
            .status("CONFIRMED")
            .customerId(1L)
            .customerName("John Doe")
            .restaurantId(2L)
            .restaurantName("Another Restaurant")
            .tableId(2L)
            .tableNumber(202)
            .tableCapacity(6)
            .build();
        
        when(reservationService.getReservationsByCustomerId(1L))
            .thenReturn(Arrays.asList(reservationResponse, reservation2));
        
        // Act & Assert
        mockMvc.perform(get("/api/reservations/customer/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(2)))
            .andExpect(jsonPath("$[0].id", is(1)))
            .andExpect(jsonPath("$[0].restaurantName", is("Test Restaurant")))
            .andExpect(jsonPath("$[1].id", is(2)))
            .andExpect(jsonPath("$[1].restaurantName", is("Another Restaurant")));
    }
    
    @Test
    void cancelReservation_ShouldReturnCancelledReservation() throws Exception {
        // Arrange
        reservationResponse.setStatus("CANCELLED");
        when(reservationService.cancelReservation(1L)).thenReturn(reservationResponse);
        
        // Act & Assert
        mockMvc.perform(put("/api/reservations/1/cancel"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id", is(1)))
            .andExpect(jsonPath("$.status", is("CANCELLED")));
    }
}