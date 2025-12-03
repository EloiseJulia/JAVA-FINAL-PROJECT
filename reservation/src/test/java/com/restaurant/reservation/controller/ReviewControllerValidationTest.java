package com.restaurant.reservation.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.restaurant.reservation.exception.GlobalExceptionHandler;
import com.restaurant.reservation.security.JwtAuthenticationFilter;
import com.restaurant.reservation.service.ReviewService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = ReviewController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(GlobalExceptionHandler.class)
class ReviewControllerValidationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ReviewService reviewService;

    @MockBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Test
    void createReviewFailsWhenRatingOutOfRange() throws Exception {
        mockMvc.perform(post("/api/reviews?customerId=1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"reservationId":1,"rating":6,"comment":"too high"}
                    """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("Rating must be at most 5")));
    }

    @Test
    void createReviewFailsWhenCommentMissing() throws Exception {
        mockMvc.perform(post("/api/reviews?customerId=1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"reservationId":1,"rating":5,"comment":""}
                    """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("Comment is required")));
    }
}
