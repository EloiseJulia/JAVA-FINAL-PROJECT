package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.CreateReviewRequest;
import com.restaurant.reservation_api.entity.Customer;
import com.restaurant.reservation_api.entity.Reservation;
import com.restaurant.reservation_api.entity.ReservationStatus;
import com.restaurant.reservation_api.entity.Restaurant;
import com.restaurant.reservation_api.entity.RestaurantTable;
import com.restaurant.reservation_api.exception.BusinessRuleException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.repository.CustomerRepository;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.repository.RestaurantRepository;
import com.restaurant.reservation_api.repository.ReviewRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReviewServiceTest {
    
    @Mock
    private ReviewRepository reviewRepository;
    
    @Mock
    private CustomerRepository customerRepository;
    
    @Mock
    private RestaurantRepository restaurantRepository;
    
    @Mock
    private ReservationRepository reservationRepository;
    
    @InjectMocks
    private ReviewService reviewService;
    
    private Customer customer;
    private Restaurant restaurant;
    private RestaurantTable table;
    private Reservation completedReservation;
    private CreateReviewRequest request;
    
    @BeforeEach
    void setUp() {
        customer = new Customer("John", "Doe", "john@example.com", "1234567890");
        customer.setId(1L);
        
        restaurant = new Restaurant("Test Restaurant", "123 Main St", "555-0100",
                                    LocalTime.of(10, 0), LocalTime.of(22, 0));
        restaurant.setId(1L);
        
        table = new RestaurantTable("T1", 4, restaurant);
        table.setId(1L);
        
        completedReservation = new Reservation(customer, table, 
            LocalDateTime.now().minusDays(1), 4);
        completedReservation.setStatus(ReservationStatus.COMPLETED);
        
        request = new CreateReviewRequest(1L, 5, "Great food!");
    }
    
    @Test
    void testCreateReview_Success() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));
        when(reservationRepository.findByCustomerId(1L))
            .thenReturn(List.of(completedReservation));
        when(reviewRepository.findByCustomerIdAndRestaurantId(1L, 1L))
            .thenReturn(Optional.empty());
        when(reviewRepository.save(any())).thenAnswer(invocation -> {
            var review = invocation.getArgument(0);
            return review;
        });
        
        var result = reviewService.createReview(1L, request);
        
        assertNotNull(result);
        assertEquals(5, result.rating());
        assertEquals("Great food!", result.comment());
        verify(reviewRepository, times(1)).save(any());
    }
    
    @Test
    void testCreateReview_CustomerNotFound() {
        when(customerRepository.findById(1L)).thenReturn(Optional.empty());
        
        assertThrows(ResourceNotFoundException.class, () -> {
            reviewService.createReview(1L, request);
        });
    }
    
    @Test
    void testCreateReview_NoCompletedReservation() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));
        when(reservationRepository.findByCustomerId(1L)).thenReturn(List.of());
        
        assertThrows(BusinessRuleException.class, () -> {
            reviewService.createReview(1L, request);
        });
        
        verify(reviewRepository, never()).save(any());
    }
    
    @Test
    void testCreateReview_AlreadyReviewed() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));
        when(reservationRepository.findByCustomerId(1L))
            .thenReturn(List.of(completedReservation));
        when(reviewRepository.findByCustomerIdAndRestaurantId(1L, 1L))
            .thenReturn(Optional.of(new com.restaurant.reservation_api.entity.Review()));
        
        assertThrows(BusinessRuleException.class, () -> {
            reviewService.createReview(1L, request);
        });
        
        verify(reviewRepository, never()).save(any());
    }
}

