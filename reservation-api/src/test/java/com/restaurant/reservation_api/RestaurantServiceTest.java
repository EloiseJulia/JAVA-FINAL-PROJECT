package com.restaurant.reservation_api;

import com.restaurant.reservation_api.dto.request.CreateRestaurantRequest;
import com.restaurant.reservation_api.dto.request.CreateTableRequest;
import com.restaurant.reservation_api.dto.response.RestaurantResponse;
import com.restaurant.reservation_api.dto.response.RestaurantWithReviewsResponse;
import com.restaurant.reservation_api.dto.response.TableResponse;
import com.restaurant.reservation_api.exception.BusinessException;
import com.restaurant.reservation_api.exception.ConflictException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.model.Restaurant;
import com.restaurant.reservation_api.model.RestaurantTable;
import com.restaurant.reservation_api.model.Review;
import com.restaurant.reservation_api.model.Customer;
import com.restaurant.reservation_api.repository.RestaurantRepository;
import com.restaurant.reservation_api.repository.ReviewRepository;
import com.restaurant.reservation_api.repository.TableRepository;
import com.restaurant.reservation_api.service.RestaurantService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RestaurantServiceTest {

    @Mock
    private RestaurantRepository restaurantRepository;

    @Mock
    private TableRepository tableRepository;

    @Mock
    private ReviewRepository reviewRepository;

    @InjectMocks
    private RestaurantService restaurantService;

    private Restaurant restaurant1;
    private Restaurant restaurant2;
    private RestaurantTable table1;
    private RestaurantTable table2;
    private CreateRestaurantRequest validRestaurantRequest;
    private CreateRestaurantRequest invalidRestaurantRequest;
    private CreateTableRequest validTableRequest;

    @BeforeEach
    void setUp() {
        restaurant1 = new Restaurant();
        restaurant1.setId(1L);
        restaurant1.setName("Fine Dining Restaurant");
        restaurant1.setAddress("123 Main Street");
        restaurant1.setPhone("+1234567890");
        restaurant1.setEmail("info@finedining.com");
        restaurant1.setOpeningTime(LocalTime.of(10, 0));
        restaurant1.setClosingTime(LocalTime.of(22, 0));
        restaurant1.setTables(new ArrayList<>());

        restaurant2 = new Restaurant();
        restaurant2.setId(2L);
        restaurant2.setName("Casual Bistro");
        restaurant2.setAddress("456 Oak Avenue");
        restaurant2.setPhone("+9876543210");
        restaurant2.setEmail("contact@casualbistro.com");
        restaurant2.setOpeningTime(LocalTime.of(11, 0));
        restaurant2.setClosingTime(LocalTime.of(23, 0));
        restaurant2.setTables(new ArrayList<>());

        table1 = new RestaurantTable();
        table1.setId(1L);
        table1.setTableNumber("A1");
        table1.setCapacity(4);
        table1.setRestaurant(restaurant1);
        table1.setReservations(new ArrayList<>());

        table2 = new RestaurantTable();
        table2.setId(2L);
        table2.setTableNumber("B2");
        table2.setCapacity(6);
        table2.setRestaurant(restaurant1);
        table2.setReservations(new ArrayList<>());

        restaurant1.getTables().add(table1);
        restaurant1.getTables().add(table2);

        validRestaurantRequest = new CreateRestaurantRequest(
                "New Restaurant",
                "789 Pine Road",
                "+1122334455",
                "new@restaurant.com",
                LocalTime.of(12, 0),
                LocalTime.of(21, 0));

        invalidRestaurantRequest = new CreateRestaurantRequest(
                "Invalid Restaurant",
                "Test Address",
                "+1234567890",
                "invalid@test.com",
                LocalTime.of(22, 0),
                LocalTime.of(18, 0));

        validTableRequest = new CreateTableRequest("C3", 4);
    }

    @Test
    void createRestaurant_Success() {
        // Arrange
        Restaurant newRestaurant = new Restaurant();
        newRestaurant.setId(3L);
        newRestaurant.setName(validRestaurantRequest.name());
        newRestaurant.setAddress(validRestaurantRequest.address());
        newRestaurant.setPhone(validRestaurantRequest.phone());
        newRestaurant.setEmail(validRestaurantRequest.email());
        newRestaurant.setOpeningTime(validRestaurantRequest.openingTime());
        newRestaurant.setClosingTime(validRestaurantRequest.closingTime());
        newRestaurant.setTables(new ArrayList<>()); // Ensure mutable list

        when(restaurantRepository.existsByName(validRestaurantRequest.name())).thenReturn(false);
        when(restaurantRepository.save(any(Restaurant.class))).thenReturn(newRestaurant);
        when(reviewRepository.calculateAverageRating(anyLong())).thenReturn(null);
        when(reviewRepository.countByRestaurantId(anyLong())).thenReturn(0L);

        // Act
        RestaurantResponse response = restaurantService.createRestaurant(validRestaurantRequest);

        // Assert
        assertNotNull(response);
        assertEquals(3L, response.id());
        assertEquals("New Restaurant", response.name());
        assertEquals("789 Pine Road", response.address());
        assertEquals("+1122334455", response.phone());
        assertEquals("new@restaurant.com", response.email());
        assertEquals("12:00", response.openingTime());
        assertEquals("21:00", response.closingTime());

        verify(restaurantRepository, times(1)).existsByName(validRestaurantRequest.name());
        verify(restaurantRepository, times(1)).save(any(Restaurant.class));
    }

    @Test
    void createRestaurant_OpeningAfterClosing_ThrowsBusinessException() {

        // Act & Assert
        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> restaurantService.createRestaurant(invalidRestaurantRequest));

        assertEquals("Opening time must be before closing time", exception.getMessage());
        verify(restaurantRepository, never()).existsByName(anyString());
        verify(restaurantRepository, never()).save(any(Restaurant.class));
    }

    @Test
    void createRestaurant_NameAlreadyExists_ThrowsConflictException() {
        // Arrange
        when(restaurantRepository.existsByName(validRestaurantRequest.name())).thenReturn(true);

        // Act & Assert
        ConflictException exception = assertThrows(
                ConflictException.class,
                () -> restaurantService.createRestaurant(validRestaurantRequest));

        assertEquals("Restaurant with this name already exists", exception.getMessage());
        verify(restaurantRepository, times(1)).existsByName(validRestaurantRequest.name());
        verify(restaurantRepository, never()).save(any(Restaurant.class));
    }

    @Test
    void createRestaurant_OpeningTimeBefore6AM_ThrowsBusinessException() {
        // Arrange
        CreateRestaurantRequest earlyOpeningRequest = new CreateRestaurantRequest(
                "Early Restaurant",
                "Test Address",
                "+1234567890",
                "early@test.com",
                LocalTime.of(5, 0),
                LocalTime.of(22, 0));

        // Act & Assert
        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> restaurantService.createRestaurant(earlyOpeningRequest));

        assertEquals("Opening time cannot be before 6:00 AM", exception.getMessage());
    }

    @Test
    void getRestaurantById_Success() {
        // Arrange
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant1));
        when(reviewRepository.calculateAverageRating(1L)).thenReturn(4.5);
        when(reviewRepository.countByRestaurantId(1L)).thenReturn(10L);

        // Act
        RestaurantResponse response = restaurantService.getRestaurantById(1L);

        // Assert
        assertNotNull(response);
        assertEquals(1L, response.id());
        assertEquals("Fine Dining Restaurant", response.name());
        assertEquals("123 Main Street", response.address());
        assertEquals(4.5, response.averageRating());
        assertEquals(10, response.reviewCount());

        verify(restaurantRepository, times(1)).findById(1L);
        verify(reviewRepository, times(1)).calculateAverageRating(1L);
        verify(reviewRepository, times(1)).countByRestaurantId(1L);
    }

    @Test
    void getRestaurantById_RestaurantNotFound_ThrowsResourceNotFoundException() {
        // Arrange
        when(restaurantRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> restaurantService.getRestaurantById(99L));

        assertEquals("Restaurant not found with id: 99", exception.getMessage());
        verify(restaurantRepository, times(1)).findById(99L);
    }

    @Test
    void getAllRestaurants_Success() {
        // Arrange
        List<Restaurant> restaurants = Arrays.asList(restaurant1, restaurant2);
        when(restaurantRepository.findAll()).thenReturn(restaurants);
        when(reviewRepository.calculateAverageRating(1L)).thenReturn(4.5);
        when(reviewRepository.countByRestaurantId(1L)).thenReturn(10L);
        when(reviewRepository.calculateAverageRating(2L)).thenReturn(3.8);
        when(reviewRepository.countByRestaurantId(2L)).thenReturn(5L);

        // Act
        List<RestaurantResponse> responses = restaurantService.getAllRestaurants();

        // Assert
        assertNotNull(responses);
        assertEquals(2, responses.size());

        RestaurantResponse response1 = responses.get(0);
        assertEquals(1L, response1.id());
        assertEquals("Fine Dining Restaurant", response1.name());

        RestaurantResponse response2 = responses.get(1);
        assertEquals(2L, response2.id());
        assertEquals("Casual Bistro", response2.name());

        verify(restaurantRepository, times(1)).findAll();
    }

    @Test
    void getAllRestaurants_EmptyList() {
        // Arrange
        when(restaurantRepository.findAll()).thenReturn(Collections.emptyList());

        // Act
        List<RestaurantResponse> responses = restaurantService.getAllRestaurants();

        // Assert
        assertNotNull(responses);
        assertTrue(responses.isEmpty());
        verify(restaurantRepository, times(1)).findAll();
    }

    @Test
    void getRestaurantWithReviews_Success() {
        // Arrange
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant1));
        when(reviewRepository.calculateAverageRating(1L)).thenReturn(4.5);
        when(reviewRepository.countByRestaurantId(1L)).thenReturn(2L);

        // Create test reviews
        Customer customer1 = new Customer();
        customer1.setId(1L);
        customer1.setFullName("John Doe");
        customer1.setEmail("john@example.com");
        customer1.setPhone("+1234567890");

        Customer customer2 = new Customer();
        customer2.setId(2L);
        customer2.setFullName("Jane Smith");
        customer2.setEmail("jane@example.com");
        customer2.setPhone("+9876543210");

        Review review1 = new Review();
        review1.setId(1L);
        review1.setRating(5);
        review1.setComment("Excellent!");
        review1.setCreatedAt(java.time.LocalDateTime.now().minusDays(1));
        review1.setCustomer(customer1);
        review1.setRestaurant(restaurant1);

        Review review2 = new Review();
        review2.setId(2L);
        review2.setRating(4);
        review2.setComment("Good experience");
        review2.setCreatedAt(java.time.LocalDateTime.now().minusDays(2));
        review2.setUpdatedAt(java.time.LocalDateTime.now().minusDays(1));
        review2.setCustomer(customer2);
        review2.setRestaurant(restaurant1);

        List<Review> reviews = Arrays.asList(review1, review2);
        when(reviewRepository.findByRestaurantIdOrderByCreatedAtDesc(1L)).thenReturn(reviews);

        // Act
        RestaurantWithReviewsResponse response = restaurantService.getRestaurantWithReviews(1L);

        // Assert
        assertNotNull(response);
        assertEquals(1L, response.id());
        assertEquals("Fine Dining Restaurant", response.name());
        assertEquals(4.5, response.averageRating());
        assertEquals(2, response.reviewCount());
        assertEquals(2, response.reviews().size());

        // Check first review
        var firstReview = response.reviews().get(0);
        assertEquals(5, firstReview.rating());
        assertEquals("Excellent!", firstReview.comment());
        assertEquals(1L, firstReview.customer().id());
        assertEquals("John Doe", firstReview.customer().fullName());

        verify(restaurantRepository, times(1)).findById(1L);
        verify(reviewRepository, times(1)).calculateAverageRating(1L);
        verify(reviewRepository, times(1)).countByRestaurantId(1L);
        verify(reviewRepository, times(1)).findByRestaurantIdOrderByCreatedAtDesc(1L);
    }

    @Test
    void addTableToRestaurant_Success() {
        // Arrange
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant1));
        when(tableRepository.existsByTableNumber("C3")).thenReturn(false);

        RestaurantTable newTable = new RestaurantTable();
        newTable.setId(3L);
        newTable.setTableNumber("C3");
        newTable.setCapacity(4);
        newTable.setRestaurant(restaurant1);

        when(tableRepository.save(any(RestaurantTable.class))).thenReturn(newTable);

        // Act
        TableResponse response = restaurantService.addTableToRestaurant(1L, validTableRequest);

        // Assert
        assertNotNull(response);
        assertEquals(3L, response.id());
        assertEquals("C3", response.tableNumber());
        assertEquals(4, response.capacity());
        assertEquals(1L, response.restaurantId());

        verify(restaurantRepository, times(1)).findById(1L);
        verify(tableRepository, times(1)).existsByTableNumber("C3");
        verify(tableRepository, times(1)).save(any(RestaurantTable.class));
    }

    @Test
    void addTableToRestaurant_RestaurantNotFound_ThrowsResourceNotFoundException() {
        // Arrange
        when(restaurantRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> restaurantService.addTableToRestaurant(99L, validTableRequest));

        assertEquals("Restaurant not found with id: 99", exception.getMessage());
        verify(restaurantRepository, times(1)).findById(99L);
        verify(tableRepository, never()).existsByTableNumber(anyString());
        verify(tableRepository, never()).save(any(RestaurantTable.class));
    }

    @Test
    void addTableToRestaurant_TableNumberExists_ThrowsConflictException() {
        // Arrange
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant1));
        when(tableRepository.existsByTableNumber("C3")).thenReturn(true);

        // Act & Assert
        ConflictException exception = assertThrows(
                ConflictException.class,
                () -> restaurantService.addTableToRestaurant(1L, validTableRequest));

        assertEquals("Table with this number already exists", exception.getMessage());
        verify(restaurantRepository, times(1)).findById(1L);
        verify(tableRepository, times(1)).existsByTableNumber("C3");
        verify(tableRepository, never()).save(any(RestaurantTable.class));
    }

    @Test
    void getRestaurantTables_Success() {
        // Arrange
        List<RestaurantTable> tables = Arrays.asList(table1, table2);
        when(tableRepository.findByRestaurantId(1L)).thenReturn(tables);

        // Act
        List<TableResponse> responses = restaurantService.getRestaurantTables(1L);

        // Assert
        assertNotNull(responses);
        assertEquals(2, responses.size());

        TableResponse response1 = responses.get(0);
        assertEquals(1L, response1.id());
        assertEquals("A1", response1.tableNumber());
        assertEquals(4, response1.capacity());
        assertEquals(1L, response1.restaurantId());

        TableResponse response2 = responses.get(1);
        assertEquals(2L, response2.id());
        assertEquals("B2", response2.tableNumber());
        assertEquals(6, response2.capacity());
        assertEquals(1L, response2.restaurantId());

        verify(tableRepository, times(1)).findByRestaurantId(1L);
    }

    @Test
    void getRestaurantTables_EmptyList() {
        // Arrange
        when(tableRepository.findByRestaurantId(1L)).thenReturn(Collections.emptyList());

        // Act
        List<TableResponse> responses = restaurantService.getRestaurantTables(1L);

        // Assert
        assertNotNull(responses);
        assertTrue(responses.isEmpty());
        verify(tableRepository, times(1)).findByRestaurantId(1L);
    }

    @Test
    void deleteTable_Success() {
        // Arrange
        when(tableRepository.findById(1L)).thenReturn(Optional.of(table1));
        doNothing().when(tableRepository).delete(table1);

        // Act
        restaurantService.deleteTable(1L);

        // Assert
        verify(tableRepository, times(1)).findById(1L);
        verify(tableRepository, times(1)).delete(table1);
    }

    @Test
    void deleteTable_TableNotFound_ThrowsResourceNotFoundException() {
        // Arrange
        when(tableRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> restaurantService.deleteTable(99L));

        assertEquals("Table not found", exception.getMessage());
        verify(tableRepository, times(1)).findById(99L);
        verify(tableRepository, never()).delete(any(RestaurantTable.class));
    }

    @Test
    void deleteTable_TableHasReservations_ThrowsBusinessException() {
        // Arrange
        RestaurantTable tableWithReservations = new RestaurantTable();
        tableWithReservations.setId(1L);
        tableWithReservations.setTableNumber("A1");
        tableWithReservations.setCapacity(4);
        tableWithReservations.setReservations(Collections.singletonList(
                new com.restaurant.reservation_api.model.Reservation()));

        when(tableRepository.findById(1L)).thenReturn(Optional.of(tableWithReservations));

        // Act & Assert
        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> restaurantService.deleteTable(1L));

        assertEquals("Cannot delete table with existing reservations", exception.getMessage());
        verify(tableRepository, times(1)).findById(1L);
        verify(tableRepository, never()).delete(any(RestaurantTable.class));
    }

    @Test
    void getRestaurantWithReviews_NoReviews() {
        // Arrange
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant1));
        when(reviewRepository.calculateAverageRating(1L)).thenReturn(null);
        when(reviewRepository.countByRestaurantId(1L)).thenReturn(0L);
        when(reviewRepository.findByRestaurantIdOrderByCreatedAtDesc(1L)).thenReturn(Collections.emptyList());

        // Act
        RestaurantWithReviewsResponse response = restaurantService.getRestaurantWithReviews(1L);

        // Assert
        assertNotNull(response);
        assertEquals(1L, response.id());
        assertNull(response.averageRating());
        assertEquals(0, response.reviewCount());
        assertTrue(response.reviews().isEmpty());

        verify(restaurantRepository, times(1)).findById(1L);
        verify(reviewRepository, times(1)).calculateAverageRating(1L);
        verify(reviewRepository, times(1)).countByRestaurantId(1L);
        verify(reviewRepository, times(1)).findByRestaurantIdOrderByCreatedAtDesc(1L);
    }
}