package com.restaurant.reservation_api.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.restaurant.reservation_api.dto.response.AuthResponse;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldRejectWhenNoToken() throws Exception {
        mockMvc.perform(get("/api/reservations/1"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldRegisterAndCreateReservationWithJwt() throws Exception {
        AuthResponse auth = registerUser("alice@example.com");

        Map<String, Object> reservation = new HashMap<>();
        reservation.put("customerId", auth.getCustomerId());
        reservation.put("tableId", 1);
        reservation.put("date", LocalDate.now().plusDays(1).toString());
        reservation.put("time", "12:00:00");
        reservation.put("numGuests", 2);

        mockMvc.perform(post("/api/reservations")
                        .header("Authorization", "Bearer " + auth.getAccessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reservation)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.customerId").value(auth.getCustomerId()))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    private AuthResponse registerUser(String email) throws Exception {
        Map<String, Object> request = new HashMap<>();
        request.put("firstName", "Alice");
        request.put("lastName", "Wonder");
        request.put("email", email);
        request.put("phoneNumber", "+1234567890");
        request.put("password", "Secret123");

        MvcResult result = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andReturn();

        return objectMapper.readValue(result.getResponse().getContentAsString(), AuthResponse.class);
    }
}
