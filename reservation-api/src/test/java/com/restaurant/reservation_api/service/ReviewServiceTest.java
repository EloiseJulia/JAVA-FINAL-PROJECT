package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.CreateReviewRequest;
import com.restaurant.reservation_api.exception.ConflictException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.exception.ValidationException;
import com.restaurant.reservation_api.model.entity.Customer;
import com.restaurant.reservation_api.model.entity.Reservation;
import com.restaurant.reservation_api.model.entity.Restaurant;
import com.restaurant.reservation_api.model.entity.Table;
import com.restaurant.reservation_api.model.enums.ReservationStatus;
import com.restaurant.reservation_api.repository.ReviewRepository;
import com.restaurant.reservation_api.repository.ReservationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReviewServiceTest {

    @Mock
    private ReviewRepository reviewRepository;

    @Mock
    private CustomerService customerService;

    @Mock
    private ReservationRepository reservationRepository;

    @InjectMocks
    private ReviewService reviewService;

    private Customer customer;
    private Restaurant restaurant;
    private Table table;
    private Reservation reservation;
    private CreateReviewRequest request;

    @BeforeEach
    void setUp() {
        customer = new Customer();
        customer.setId(1L);

        restaurant = new Restaurant();
        restaurant.setId(1L);

        table = new Table();
        table.setRestaurant(restaurant);

        reservation = new Reservation();
        reservation.setId(1L);
        reservation.setCustomer(customer);
        reservation.setTable(table);
        reservation.setStatus(ReservationStatus.COMPLETED);

        request = new CreateReviewRequest(1L, 1L, 5, "Great experience!");
    }

    @Test
    void createReview_success() {
        when(customerService.getCustomerEntity(1L)).thenReturn(customer);
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));
        when(reviewRepository.findByReservationId(1L)).thenReturn(Optional.empty());
        when(reviewRepository.save(any())).thenAnswer(invocation -> {
            var review = invocation.getArgument(0);
            return review;
        });

        var response = reviewService.createReview(request, 1L);

        assertNotNull(response);
        assertEquals(5, response.rating());
        verify(reviewRepository).save(any());
    }

    @Test
    void createReview_throwsException_whenReservationNotCompleted() {
        reservation.setStatus(ReservationStatus.PENDING);

        when(customerService.getCustomerEntity(1L)).thenReturn(customer);
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));

        assertThrows(ValidationException.class, () -> reviewService.createReview(request, 1L));
        verify(reviewRepository, never()).save(any());
    }

    @Test
    void createReview_throwsException_whenCustomerMismatch() {
        Customer otherCustomer = new Customer();
        otherCustomer.setId(2L);

        when(customerService.getCustomerEntity(2L)).thenReturn(otherCustomer);
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));

        assertThrows(ValidationException.class, () -> reviewService.createReview(request, 2L));
    }

    @Test
    void createReview_throwsException_whenReviewExists() {
        when(customerService.getCustomerEntity(1L)).thenReturn(customer);
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));
        when(reviewRepository.findByReservationId(1L)).thenReturn(Optional.of(new com.restaurant.reservation_api.model.entity.Review()));

        assertThrows(ConflictException.class, () -> reviewService.createReview(request, 1L));
    }

    @Test
    void getAverageRating_returnsZero_whenNoReviews() {
        when(reviewRepository.calculateAverageRating(1L)).thenReturn(null);

        Double average = reviewService.getAverageRating(1L);

        assertEquals(0.0, average);
    }
}

