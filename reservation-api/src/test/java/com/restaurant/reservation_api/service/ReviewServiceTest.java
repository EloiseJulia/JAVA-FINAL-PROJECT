package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.CreateReviewRequest;
import com.restaurant.reservation_api.exception.ConflictException;
import com.restaurant.reservation_api.model.*;
import com.restaurant.reservation_api.repository.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReviewServiceTest {
    @Mock
    private ReviewRepository reviewRepository;
    @Mock
    private ReservationRepository reservationRepository;
    @InjectMocks
    private ReviewService reviewService;

    @Test
    void createReview_Success() {
        Restaurant r = new Restaurant();
        RestaurantTable t = new RestaurantTable();
        t.setRestaurant(r);
        Reservation res = new Reservation();
        res.setStatus(ReservationStatus.COMPLETED);
        res.setTable(t);
        res.setId(1L);

        when(reservationRepository.findById(1L)).thenReturn(Optional.of(res));

        when(reviewRepository.existsByReservation_Id(1L)).thenReturn(false);

        reviewService.createReview(new CreateReviewRequest(1L, 5, "Great!"));
        verify(reviewRepository).save(any(Review.class));
    }

    @Test
    void createReview_NotCompleted_ThrowsConflict() {
        Reservation res = new Reservation();
        res.setStatus(ReservationStatus.CONFIRMED);

        when(reservationRepository.findById(1L)).thenReturn(Optional.of(res));

        assertThrows(ConflictException.class, () -> reviewService.createReview(new CreateReviewRequest(1L, 5, "Bad")));
    }

    @Test
    void createReview_AlreadyReviewed_ThrowsConflict() {
        Reservation res = new Reservation();
        res.setStatus(ReservationStatus.COMPLETED);
        res.setId(1L);

        when(reservationRepository.findById(1L)).thenReturn(Optional.of(res));

        when(reviewRepository.existsByReservation_Id(1L)).thenReturn(true);

        assertThrows(ConflictException.class,
                () -> reviewService.createReview(new CreateReviewRequest(1L, 5, "Duplicate")));
    }
}