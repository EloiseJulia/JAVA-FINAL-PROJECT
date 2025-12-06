package com.restaurant.reservation_api.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import com.restaurant.reservation_api.dto.request.ReviewRequest;
import com.restaurant.reservation_api.dto.response.ReviewResponse;
import com.restaurant.reservation_api.enums.ReservationStatus;
import com.restaurant.reservation_api.enums.Role;
import com.restaurant.reservation_api.exception.ConflictException;
import com.restaurant.reservation_api.model.*;
import com.restaurant.reservation_api.repository.*;

@ExtendWith(MockitoExtension.class)
class ReviewServiceTest {

    @Mock
    private ReviewRepository reviewRepository;
    @Mock
    private ReservationRepository reservationRepository;
    @Mock
    private RestaurantRepository restaurantRepository;
    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private ReviewService reviewService;

    private Customer mockCustomer;
    private Restaurant mockRestaurant;
    private ReviewRequest mockRequest;

    @BeforeEach
    void setUp() {
        mockCustomer = new Customer();
        mockCustomer.setId(1L);
        mockCustomer.setUserName("Alice");
        mockCustomer.setEmail("alice@test.com");
        mockCustomer.setRole(Role.CUSTOMER);

        mockRestaurant = new Restaurant();
        mockRestaurant.setId(10L);
        mockRestaurant.setName("Pasta Palace");

        mockRequest = new ReviewRequest();
        mockRequest.setRestaurantId(10L);
        mockRequest.setRating(5);
        mockRequest.setComment("Great food!");
    }

    @Test
    void createReview_Success() {
        // Given
        when(customerRepository.findByEmail("alice@test.com")).thenReturn(Optional.of(mockCustomer));
        when(restaurantRepository.findById(10L)).thenReturn(Optional.of(mockRestaurant));
        when(reservationRepository.hasCompletedReservation(
                eq(1L), eq(10L), eq(ReservationStatus.COMPLETED))).thenReturn(true);
        when(reviewRepository.save(any(Review.class))).thenAnswer(invocation -> {
            Review r = invocation.getArgument(0);
            r.setId(100L);
            return r;
        });

        // When
        ReviewResponse response = reviewService.createReview(mockRequest, "alice@test.com");

        // Then
        assertNotNull(response);
        assertEquals("Alice", response.getCustomerName());
        assertEquals(5, response.getRating());
        assertEquals("Great food!", response.getComment());

        verify(reviewRepository, times(1)).save(any(Review.class));
    }

    @Test
    void createReview_NoCompletedVisit_ThrowsConflictException() {
        // Given
        when(customerRepository.findByEmail("alice@test.com")).thenReturn(Optional.of(mockCustomer));
        when(restaurantRepository.findById(10L)).thenReturn(Optional.of(mockRestaurant));
        when(reservationRepository.hasCompletedReservation(
                eq(1L), eq(10L), eq(ReservationStatus.COMPLETED))).thenReturn(false);

        // When & Then
        ConflictException ex = assertThrows(ConflictException.class, () -> {
            reviewService.createReview(mockRequest, "alice@test.com");
        });

        assertEquals("You can only review restaurants after a completed visit.", ex.getMessage());

        verify(reviewRepository, never()).save(any());
    }

    @Test
    void deleteReview_NotOwner_ThrowsAccessDenied() {
        // Given
        Long reviewId = 500L;
        String hackerEmail = "hacker@test.com";

        Review existingReview = new Review();
        existingReview.setId(reviewId);
        existingReview.setCustomer(mockCustomer);

        Customer hacker = new Customer();
        hacker.setEmail(hackerEmail);
        hacker.setRole(Role.CUSTOMER);

        when(reviewRepository.findById(reviewId)).thenReturn(Optional.of(existingReview));
        when(customerRepository.findByEmail(hackerEmail)).thenReturn(Optional.of(hacker));

        // When & Then
        AccessDeniedException ex = assertThrows(AccessDeniedException.class, () -> {
            reviewService.deleteReview(reviewId, hackerEmail);
        });

        assertEquals("You do not have permission to delete this review", ex.getMessage());
        verify(reviewRepository, never()).delete(any());
    }
}
