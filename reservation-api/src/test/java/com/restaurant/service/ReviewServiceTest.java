package com.restaurant.service;

import com.restaurant.dto.ReviewListResponse;
import com.restaurant.dto.ReviewRequest;
import com.restaurant.dto.ReviewResponse;
import com.restaurant.entity.Customer;
import com.restaurant.entity.Reservation;
import com.restaurant.entity.ReservationStatus;
import com.restaurant.entity.Restaurant;
import com.restaurant.entity.Review;
import com.restaurant.exception.ConflictException;
import com.restaurant.repository.ReservationRepository;
import com.restaurant.repository.RestaurantRepository;
import com.restaurant.repository.ReviewRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReviewServiceTest {

    @Mock
    private ReviewRepository reviewRepository;
    @Mock
    private ReservationRepository reservationRepository;
    @Mock
    private RestaurantRepository restaurantRepository;

    @InjectMocks
    private ReviewService reviewService;

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void createReview_shouldRejectNonOwner() {
        Reservation reservation = buildReservation("owner@example.com", ReservationStatus.COMPLETED);
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));

        authenticate("intruder@example.com");

        ReviewRequest request = new ReviewRequest(1L, 5, "great");
        assertThrows(ConflictException.class, () -> reviewService.createReview(request));
        verify(reviewRepository, never()).save(any());
    }

    @Test
    void createReview_shouldRejectWhenNotCompleted() {
        Reservation reservation = buildReservation("owner@example.com", ReservationStatus.CONFIRMED);
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));

        authenticate("owner@example.com");

        ReviewRequest request = new ReviewRequest(1L, 4, "ok");
        assertThrows(ConflictException.class, () -> reviewService.createReview(request));
    }

    @Test
    void createReview_shouldRejectDuplicate() {
        Reservation reservation = buildReservation("owner@example.com", ReservationStatus.COMPLETED);
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));
        when(reviewRepository.existsByReservationId(1L)).thenReturn(true);

        authenticate("owner@example.com");

        ReviewRequest request = new ReviewRequest(1L, 4, "ok");
        assertThrows(ConflictException.class, () -> reviewService.createReview(request));
        verify(reviewRepository, never()).save(any());
    }

    @Test
    void getReviews_shouldReturnAverageAndList() {
        when(restaurantRepository.existsById(1L)).thenReturn(true);

        Review review1 = buildReview(1L, 4);
        Review review2 = buildReview(2L, 2);
        when(reviewRepository.findByRestaurantId(1L)).thenReturn(List.of(review1, review2));

        ReviewListResponse response = reviewService.getReviewsForRestaurant(1L);

        assertEquals(1L, response.restaurantId());
        assertEquals(3.0, response.averageRating());
        assertEquals(2, response.reviews().size());
    }

    private void authenticate(String email) {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(email, null, List.of()));
    }

    private Reservation buildReservation(String customerEmail, ReservationStatus status) {
        Customer customer = new Customer();
        customer.setEmail(customerEmail);
        ReflectionTestUtils.setField(customer, "id", 10L);

        Restaurant restaurant = new Restaurant();
        ReflectionTestUtils.setField(restaurant, "id", 5L);

        Reservation reservation = new Reservation();
        reservation.setCustomer(customer);
        reservation.setStatus(status);
        ReflectionTestUtils.setField(reservation, "id", 1L);
        reservation.setReservationDate(java.time.LocalDate.now());
        reservation.setReservationTime(java.time.LocalTime.NOON);

        com.restaurant.entity.RestaurantTable table = new com.restaurant.entity.RestaurantTable();
        table.setRestaurant(restaurant);
        reservation.setTable(table);
        return reservation;
    }

    private Review buildReview(Long reservationId, int rating) {
        Reservation reservation = buildReservation("owner@example.com", ReservationStatus.COMPLETED);
        ReflectionTestUtils.setField(reservation, "id", reservationId);

        Restaurant restaurant = new Restaurant();
        ReflectionTestUtils.setField(restaurant, "id", 1L);

        Review review = new Review();
        ReflectionTestUtils.setField(review, "id", reservationId);
        review.setRating(rating);
        review.setReservation(reservation);
        review.setRestaurant(restaurant);
        return review;
    }
}
