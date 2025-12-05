package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.ReviewDTO;
import com.restaurant.reservation_api.dto.ReviewRequestDTO;
import com.restaurant.reservation_api.entity.*;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.exception.ValidationException;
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
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.security.core.Authentication;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ReviewServiceTest {

    @Mock
    private ReviewRepository reviewRepository;
    @Mock
    private RestaurantRepository restaurantRepository;
    @Mock
    private ReservationRepository reservationRepository;
    @Mock
    private CustomerRepository customerRepository;
    
    @InjectMocks
    private ReviewService reviewService;
    
    private Restaurant restaurant;
    private Customer customer;
    private TableEntity table;
    private Reservation completedReservation;
    private Authentication authentication;
    
    @BeforeEach
    void setUp() {
        restaurant = new Restaurant();
        restaurant.setId(1L);
        restaurant.setName("Test Restaurant");
        
        customer = new Customer();
        customer.setId(1L);
        customer.setName("Test User");
        customer.setEmail("testuser@example.com");
        
        table = new TableEntity();
        table.setId(1L);
        table.setCapacity(4);
        table.setTableNumber("T1");
        table.setRestaurant(restaurant);
        
        completedReservation = new Reservation();
        completedReservation.setId(1L);
        completedReservation.setCustomer(customer);
        completedReservation.setTable(table);
        completedReservation.setStatus(ReservationStatus.COMPLETED);
        
        authentication = mock(Authentication.class);
        when(authentication.getName()).thenReturn("testuser");
    }
    
    /* ---------- 1. Create Comment - Success ---------- */
    @Test
    void createReview_Success() {
        when(customerRepository.findByEmail(eq("testuser@example.com"))).thenReturn(Optional.of(customer));
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));
        when(reservationRepository.findByCustomerId(1L)).thenReturn(List.of(completedReservation));
        
        when(reviewRepository.save(any(Review.class))).thenAnswer(inv -> {
            Review r = inv.getArgument(0);
            r.setId(100L);
            return r;
        });
        
        ReviewRequestDTO request = new ReviewRequestDTO();
        request.setRestaurantId(1L);
        request.setRating(5);
        request.setComment("Great food!");
        
        ReviewDTO result = reviewService.createReview(request, authentication);
        
        assertNotNull(result);
        assertEquals(100L, result.getId());
        assertEquals(5, result.getRating());
        assertEquals("Great food!", result.getComment());
        verify(reviewRepository, times(1)).save(any(Review.class));
    }
    
    /* ---------- 2. Create Comment - Booking Not Completed ---------- */
    @Test
    void createReview_NoCompletedReservation() {
        Reservation pendingReservation = new Reservation();
        pendingReservation.setId(2L);
        pendingReservation.setCustomer(customer);
        pendingReservation.setTable(table);
        pendingReservation.setStatus(ReservationStatus.PENDING);
        
        when(customerRepository.findByEmail(eq("testuser@example.com"))).thenReturn(Optional.of(customer));
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));
        when(reservationRepository.findByCustomerId(1L)).thenReturn(List.of(pendingReservation));
        
        ReviewRequestDTO request = new ReviewRequestDTO();
        request.setRestaurantId(1L);
        request.setRating(3);
        request.setComment("Cannot review");
        
        assertThrows(ValidationException.class, 
                () -> reviewService.createReview(request, authentication));
        verify(reviewRepository, never()).save(any());
    }
    
    /* ---------- 3. Create Comment - Customer Does Not Exist ---------- */
    @Test
    void createReview_CustomerNotFound() {
        when(customerRepository.findByEmail(eq("testuser@example.com"))).thenReturn(Optional.empty());
        
        ReviewRequestDTO request = new ReviewRequestDTO();
        request.setRestaurantId(1L);
        request.setRating(5);
        request.setComment("Great food!");
        
        assertThrows(ResourceNotFoundException.class,
                () -> reviewService.createReview(request, authentication));
        verify(reviewRepository, never()).save(any());
    }
    
    /* ---------- 4. Create Comment - Restaurant Does Not Exist ---------- */
    @Test
    void createReview_RestaurantNotFound() {
        when(customerRepository.findByEmail(eq("testuser@example.com"))).thenReturn(Optional.of(customer));
        when(restaurantRepository.findById(999L)).thenReturn(Optional.empty());
        
        ReviewRequestDTO request = new ReviewRequestDTO();
        request.setRestaurantId(999L);
        request.setRating(5);
        request.setComment("Great food!");
        
        assertThrows(ResourceNotFoundException.class,
                () -> reviewService.createReview(request, authentication));
        verify(reviewRepository, never()).save(any());
    }
    
    /* ---------- 5. Create Comments - Complete Reservations for Different Restaurants ---------- */
    @Test
    void createReview_DifferentRestaurantCompleted() {
        Restaurant differentRestaurant = new Restaurant();
        differentRestaurant.setId(2L);
        differentRestaurant.setName("Different Restaurant");
        
        TableEntity differentTable = new TableEntity();
        differentTable.setId(2L);
        differentTable.setRestaurant(differentRestaurant);
        
        Reservation differentRestaurantReservation = new Reservation();
        differentRestaurantReservation.setId(3L);
        differentRestaurantReservation.setCustomer(customer);
        differentRestaurantReservation.setTable(differentTable);
        differentRestaurantReservation.setStatus(ReservationStatus.COMPLETED);
        
        when(customerRepository.findByEmail(eq("testuser@example.com"))).thenReturn(Optional.of(customer));
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));
        when(reservationRepository.findByCustomerId(1L)).thenReturn(List.of(differentRestaurantReservation));
        
        ReviewRequestDTO request = new ReviewRequestDTO();
        request.setRestaurantId(1L);
        request.setRating(5);
        request.setComment("Great food!");
        
        assertThrows(ValidationException.class,
                () -> reviewService.createReview(request, authentication));
        verify(reviewRepository, never()).save(any());
    }
    
    /* ---------- 6. Create Comments - Multiple Bookings, Including Completed and Incomplete ---------- */
    @Test
    void createReview_MultipleReservationsWithCompleted() {
        Reservation pendingReservation = new Reservation();
        pendingReservation.setId(2L);
        pendingReservation.setCustomer(customer);
        pendingReservation.setTable(table);
        pendingReservation.setStatus(ReservationStatus.PENDING);
        
        when(customerRepository.findByEmail(eq("testuser@example.com"))).thenReturn(Optional.of(customer));
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));
        when(reservationRepository.findByCustomerId(1L)).thenReturn(List.of(pendingReservation, completedReservation));
        
        when(reviewRepository.save(any(Review.class))).thenAnswer(inv -> {
            Review r = inv.getArgument(0);
            r.setId(100L);
            return r;
        });
        
        ReviewRequestDTO request = new ReviewRequestDTO();
        request.setRestaurantId(1L);
        request.setRating(4);
        request.setComment("Good experience!");
        
        ReviewDTO result = reviewService.createReview(request, authentication);
        
        assertNotNull(result);
        assertEquals(100L, result.getId());
        assertEquals(4, result.getRating());
        verify(reviewRepository, times(1)).save(any(Review.class));
    }
}