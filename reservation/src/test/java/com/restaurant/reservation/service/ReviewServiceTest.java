package com.restaurant.reservation.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.restaurant.reservation.dto.request.CreateReviewRequest;
import com.restaurant.reservation.dto.response.ReviewResponse;
import com.restaurant.reservation.exception.BusinessConflictException;
import com.restaurant.reservation.exception.ForbiddenException;
import com.restaurant.reservation.exception.ResourceNotFoundException;
import com.restaurant.reservation.model.Customer;
import com.restaurant.reservation.model.Reservation;
import com.restaurant.reservation.model.ReservationStatus;
import com.restaurant.reservation.model.Restaurant;
import com.restaurant.reservation.model.RestaurantTable;
import com.restaurant.reservation.model.Review;
import com.restaurant.reservation.repository.ReservationRepository;
import com.restaurant.reservation.repository.ReviewRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class ReviewServiceTest {

    @Mock
    private ReviewRepository reviewRepository;
    @Mock
    private ReservationRepository reservationRepository;

    @InjectMocks
    private ReviewService reviewService;

    @Test
    void createReviewSucceedsForCompletedReservation() {
        CreateReviewRequest request = new CreateReviewRequest();
        request.setReservationId(1L);
        request.setRating(5);
        request.setComment("Great!");

        Reservation reservation = buildReservation(ReservationStatus.COMPLETED, 1L);
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));
        when(reviewRepository.save(any(Review.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ReviewResponse response = reviewService.createReview(1L, request);

        assertThat(response.getRating()).isEqualTo(5);
        assertThat(response.getComment()).isEqualTo("Great!");
        assertThat(response.getCustomerId()).isEqualTo(1L);
    }

    @Test
    void createReviewFailsWhenNotCompleted() {
        CreateReviewRequest request = new CreateReviewRequest();
        request.setReservationId(1L);
        request.setRating(4);
        request.setComment("Ok");

        Reservation reservation = buildReservation(ReservationStatus.PENDING, 1L);
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));

        assertThrows(BusinessConflictException.class,
            () -> reviewService.createReview(1L, request));
    }

    @Test
    void createReviewFailsForWrongCustomer() {
        CreateReviewRequest request = new CreateReviewRequest();
        request.setReservationId(1L);
        request.setRating(4);
        request.setComment("Ok");

        Reservation reservation = buildReservation(ReservationStatus.COMPLETED, 2L);
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));

        assertThrows(ForbiddenException.class,
            () -> reviewService.createReview(1L, request));

    }

    @Test
    void createReviewFailsWhenReservationNotFound() {
        CreateReviewRequest request = new CreateReviewRequest();
        request.setReservationId(99L);
        request.setRating(4);
        request.setComment("Ok");

        when(reservationRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
            () -> reviewService.createReview(1L, request));
    }

    @Test
    void createReviewFailsWhenAlreadyReviewed() {
        CreateReviewRequest request = new CreateReviewRequest();
        request.setReservationId(1L);
        request.setRating(4);
        request.setComment("Ok");

        Reservation reservation = buildReservation(ReservationStatus.COMPLETED, 1L);
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));
        when(reviewRepository.existsByReservationId(1L)).thenReturn(true);

        assertThrows(BusinessConflictException.class,
            () -> reviewService.createReview(1L, request));
    }

    private Reservation buildReservation(ReservationStatus status, Long customerId) {
        Reservation reservation = new Reservation();
        reservation.setStatus(status);
        Customer customer = new Customer();
        customer.setName("Alice");
        customer.setEmail("alice@example.com");
        ReflectionTestUtils.setField(customer, "id", customerId);
        reservation.setCustomer(customer);
        Restaurant restaurant = new Restaurant();
        restaurant.setName("Demo");
        restaurant.setAddress("Addr");
        restaurant.setPhone("123");
        RestaurantTable table = new RestaurantTable();
        table.setTableNumber("T1");
        table.setCapacity(2);
        table.setRestaurant(restaurant);
        reservation.setRestaurantTable(table);
        return reservation;
    }
}
