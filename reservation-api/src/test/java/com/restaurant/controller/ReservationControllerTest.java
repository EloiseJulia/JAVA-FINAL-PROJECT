package com.restaurant.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.restaurant.dto.request.CreateReservationRequest;
import com.restaurant.model.*;
import com.restaurant.service.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Import(ReservationControllerTestConfig.class)
class ReservationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ReservationService reservationService;

    private CreateReservationRequest validRequest;
    private Reservation mockReservation;

    @BeforeEach
    void setUp() {
        validRequest = new CreateReservationRequest();
        validRequest.restaurantId = 1L;
        validRequest.tableId = 1L;
        validRequest.customerId = 1L;
        validRequest.date = LocalDate.now().plusDays(1);
        validRequest.time = LocalTime.of(18, 0);
        validRequest.numGuests = 2;
        validRequest.durationMinutes = 120;

        mockReservation = new Reservation();
        mockReservation.setId(1L);
        mockReservation.setDate(validRequest.date);
        mockReservation.setTime(validRequest.time);
        mockReservation.setNumGuests(validRequest.numGuests);
        mockReservation.setStatus(ReservationStatus.CONFIRMED);
    }

    @Test
    @SuppressWarnings("null")
    void testCreateReservationSuccess() throws Exception {
        when(reservationService.create(any(CreateReservationRequest.class))).thenReturn(mockReservation);

        mockMvc.perform(post("/api/reservations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.numGuests").value(2))
                .andExpect(jsonPath("$.status").value("CONFIRMED"));
    }

    @Test
    @SuppressWarnings("null")
    void testCreateReservationWithNullCustomerId() throws Exception {
        validRequest.customerId = null;

        mockMvc.perform(post("/api/reservations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    @SuppressWarnings("null")
    void testCreateReservationWithNegativeGuests() throws Exception {
        validRequest.numGuests = -5;

        mockMvc.perform(post("/api/reservations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void testGetReservationByIdSuccess() throws Exception {
        when(reservationService.findById(1L)).thenReturn(mockReservation);

        mockMvc.perform(get("/api/reservations/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value("CONFIRMED"));
    }

    @Test
    void testGetReservationByIdNotFound() throws Exception {
        when(reservationService.findById(9999L))
                .thenThrow(new com.restaurant.exception.ResourceNotFoundException("Reservation not found"));

        mockMvc.perform(get("/api/reservations/9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Reservation not found"));
    }

    @Test
    void testCancelReservationSuccess() throws Exception {
        doNothing().when(reservationService).cancel(1L);

        mockMvc.perform(post("/api/reservations/1/cancel"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("cancelled"));
    }

    @Test
    @SuppressWarnings("null")
    void testGetCustomerReservationHistory() throws Exception {
        Reservation res2 = new Reservation();
        res2.setId(2L);
        res2.setStatus(ReservationStatus.CONFIRMED);

        when(reservationService.findByCustomer(1L)).thenReturn(List.of(mockReservation, res2));

        mockMvc.perform(get("/api/reservations/customer/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", org.hamcrest.Matchers.hasSize(2)))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[1].id").value(2));
    }

    @Test
    @SuppressWarnings("null")
    void testGetRestaurantAvailability() throws Exception {
        when(reservationService.findRestaurantAvailability(1L, LocalDate.now().plusDays(1)))
                .thenReturn(List.of(mockReservation));

        mockMvc.perform(get("/api/reservations/availability?restaurantId=1&date=2025-12-07"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", org.hamcrest.Matchers.hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(1));
    }
}

@TestConfiguration
class ReservationControllerTestConfig {
    @Bean
    public ReservationService reservationService() {
        return org.mockito.Mockito.mock(ReservationService.class);
    }
}
