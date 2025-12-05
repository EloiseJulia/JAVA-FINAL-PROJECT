package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.ReservationDTO;
import com.restaurant.reservation_api.dto.ReservationRequestDTO;
import com.restaurant.reservation_api.entity.*;
import com.restaurant.reservation_api.exception.*;
import com.restaurant.reservation_api.repository.CustomerRepository;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.repository.RestaurantRepository;
import com.restaurant.reservation_api.repository.TableRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ReservationServiceTest {

    @Mock
    private ReservationRepository reservationRepository;
    @Mock
    private TableRepository tableRepository;
    @Mock
    private CustomerRepository customerRepository;
    @Mock
    private RestaurantRepository restaurantRepository;

    @InjectMocks
    private ReservationService reservationService;

    private Restaurant restaurant1, restaurant2;
    private TableEntity t1, t2, b1, b2;
    private Customer customer;
    private User currentUser;
    private Reservation reservation;

    @BeforeEach
    void setUp() {
        restaurant1 = new Restaurant();
        restaurant1.setId(1L);
        restaurant1.setOpeningTime(LocalTime.of(18, 0));
        restaurant1.setClosingTime(LocalTime.of(22, 0));
        restaurant1.setName("Test Restaurant");
        restaurant1.setAddress("Test Address");

        t1 = new TableEntity();
        t1.setId(1L);
        t1.setCapacity(4);
        t1.setTableNumber("T1");
        t1.setRestaurant(restaurant1);

        t2 = new TableEntity();
        t2.setId(2L);
        t2.setCapacity(4);
        t2.setTableNumber("T2");
        t2.setRestaurant(restaurant1);

        restaurant2 = new Restaurant();
        restaurant2.setId(2L);
        restaurant2.setOpeningTime(LocalTime.of(17, 30));
        restaurant2.setClosingTime(LocalTime.of(21, 30));
        restaurant2.setName("Another Restaurant");
        restaurant2.setAddress("Another Address");

        b1 = new TableEntity();
        b1.setId(3L);
        b1.setCapacity(6);
        b1.setTableNumber("B1");
        b1.setRestaurant(restaurant2);

        b2 = new TableEntity();
        b2.setId(4L);
        b2.setCapacity(6);
        b2.setTableNumber("B2");
        b2.setRestaurant(restaurant2);

        customer = new Customer();
        customer.setId(1L);
        customer.setName("Test User");
        customer.setEmail("testuser@example.com");
        customer.setPhone("123456789");

        currentUser = new User();
        currentUser.setId(1L);
        currentUser.setUsername("testuser");
        currentUser.setRole(Role.USER);

        // 设置预订时间在餐厅营业时间内
        LocalDateTime tomorrow = LocalDateTime.now().plusDays(1);
        LocalDateTime reservationTime = LocalDateTime.of(
            tomorrow.toLocalDate(),
            LocalTime.of(19, 0) // 19:00 在 18:00-22:00 之间
        );
        
        reservation = new Reservation();
        reservation.setId(1L);
        reservation.setCustomer(customer);
        reservation.setTable(t1);
        reservation.setReservationTime(reservationTime);
        reservation.setGuests(2);
        reservation.setStatus(ReservationStatus.PENDING);
    }

    /* ---------- 1. Create Booking - Success ---------- */
    @Test
    void createReservation_Success() {
        when(tableRepository.findById(1L)).thenReturn(Optional.of(t1));
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant1));
        when(customerRepository.findByEmail(eq("testuser@example.com"))).thenReturn(Optional.of(customer));
        when(reservationRepository.findOverlappingReservations(eq(1L), any(), any())).thenReturn(List.of());

        when(reservationRepository.save(any())).thenAnswer(inv -> {
            Reservation r = inv.getArgument(0);
            r.setId(100L);
            r.setCustomer(customer);
            r.setTable(t1);
            r.setStatus(ReservationStatus.PENDING);
            return r;
        });

        LocalDateTime tomorrow = LocalDateTime.now().plusDays(1);
        LocalDateTime reservationTime = LocalDateTime.of(
            tomorrow.toLocalDate(),
            LocalTime.of(19, 0)
        );
        
        ReservationRequestDTO request = new ReservationRequestDTO();
        request.setRestaurantId(1L);
        request.setTableId(1L);
        request.setReservationTime(reservationTime);
        request.setGuests(2);

        ReservationDTO result = reservationService.createReservation(request, currentUser);
        assertNotNull(result);
        assertEquals(100L, result.getId());
        verify(reservationRepository, times(1)).save(any(Reservation.class));
    }

    /* ---------- 2. Create Booking - Table Does Not Exist ---------- */
    @Test
    void createReservation_TableNotFound() {
        when(tableRepository.findById(999L)).thenReturn(Optional.empty());
        
        LocalDateTime tomorrow = LocalDateTime.now().plusDays(1);
        LocalDateTime reservationTime = LocalDateTime.of(
            tomorrow.toLocalDate(),
            LocalTime.of(19, 0)
        );
        
        ReservationRequestDTO request = new ReservationRequestDTO();
        request.setRestaurantId(1L);
        request.setTableId(999L);
        request.setReservationTime(reservationTime);
        request.setGuests(2);

        assertThrows(ResourceNotFoundException.class,
                () -> reservationService.createReservation(request, currentUser));
    }

    /* ---------- 3. Create Reservation - Duplicate Reservation ---------- */
    @Test
    void createReservation_DoubleBooking() {
        when(tableRepository.findById(1L)).thenReturn(Optional.of(t1));
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant1));
        when(customerRepository.findByEmail(eq("testuser@example.com"))).thenReturn(Optional.of(customer));
        when(reservationRepository.findOverlappingReservations(eq(1L), any(), any())).thenReturn(List.of(new Reservation()));

        LocalDateTime tomorrow = LocalDateTime.now().plusDays(1);
        LocalDateTime reservationTime = LocalDateTime.of(
            tomorrow.toLocalDate(),
            LocalTime.of(19, 0)
        );
        
        ReservationRequestDTO request = new ReservationRequestDTO();
        request.setRestaurantId(1L);
        request.setTableId(1L);
        request.setReservationTime(reservationTime);
        request.setGuests(2);

        assertThrows(ReservationConflictException.class,
                () -> reservationService.createReservation(request, currentUser));
    }

    /* ---------- 4. Create Booking - Past Time ---------- */
    @Test
    void createReservation_PastTime() {
        when(tableRepository.findById(1L)).thenReturn(Optional.of(t1));
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant1));
        when(customerRepository.findByEmail(eq("testuser@example.com"))).thenReturn(Optional.of(customer));
        when(reservationRepository.findOverlappingReservations(eq(1L), any(), any())).thenReturn(List.of());

        LocalDateTime pastTime = LocalDateTime.now().minusHours(2);
        
        ReservationRequestDTO request = new ReservationRequestDTO();
        request.setRestaurantId(1L);
        request.setTableId(1L);
        request.setReservationTime(pastTime);
        request.setGuests(2);

        assertThrows(ValidationException.class,
                () -> reservationService.createReservation(request, currentUser));
    }

    /* ---------- 5. Create Booking - Excess Guests ---------- */
    @Test
    void createReservation_ExceedCapacity() {
        when(tableRepository.findById(1L)).thenReturn(Optional.of(t1));
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant1));
        when(customerRepository.findByEmail(eq("testuser@example.com"))).thenReturn(Optional.of(customer));
        when(reservationRepository.findOverlappingReservations(eq(1L), any(), any())).thenReturn(List.of());

        LocalDateTime tomorrow = LocalDateTime.now().plusDays(1);
        LocalDateTime reservationTime = LocalDateTime.of(
            tomorrow.toLocalDate(),
            LocalTime.of(19, 0)
        );
        
        ReservationRequestDTO request = new ReservationRequestDTO();
        request.setRestaurantId(1L);
        request.setTableId(1L);
        request.setReservationTime(reservationTime);
        request.setGuests(5);

        assertThrows(ValidationException.class,
                () -> reservationService.createReservation(request, currentUser));
    }

    /* ---------- 6. Create Reservation - Outside Business Hours (End Time After Closing) ---------- */
    @Test
    void createReservation_OutsideBusinessHours() {
        when(tableRepository.findById(1L)).thenReturn(Optional.of(t1));
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant1));
        when(customerRepository.findByEmail(eq("testuser@example.com"))).thenReturn(Optional.of(customer));
        when(reservationRepository.findOverlappingReservations(eq(1L), any(), any())).thenReturn(List.of());
        when(reservationRepository.save(any())).thenReturn(reservation);

        LocalDateTime tomorrow = LocalDateTime.now().plusDays(1);
        LocalDateTime outsideHours = LocalDateTime.of(
            tomorrow.toLocalDate(),
            LocalTime.of(21, 30)
        );
        
        ReservationRequestDTO request = new ReservationRequestDTO();
        request.setRestaurantId(1L);
        request.setTableId(1L);
        request.setReservationTime(outsideHours);
        request.setGuests(2);

        assertThrows(ValidationException.class,
                () -> reservationService.createReservation(request, currentUser));
    }

    /* ---------- 7. Create Booking - Customer Does Not Exist, Automatically Create ---------- */
    @Test
    void createReservation_CustomerNotExists_AutoCreate() {
        when(tableRepository.findById(1L)).thenReturn(Optional.of(t1));
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant1));
        when(customerRepository.findByEmail(eq("testuser@example.com"))).thenReturn(Optional.empty());
        when(reservationRepository.findOverlappingReservations(eq(1L), any(), any())).thenReturn(List.of());

        when(customerRepository.save(any(Customer.class))).thenAnswer(inv -> {
            Customer c = inv.getArgument(0);
            c.setId(100L);
            c.setName("testuser");
            c.setEmail("testuser@example.com");
            c.setPhone("");
            return c;
        });

        when(reservationRepository.save(any())).thenAnswer(inv -> {
            Reservation r = inv.getArgument(0);
            r.setId(100L);
            r.setCustomer(customer);
            r.setTable(t1);
            r.setStatus(ReservationStatus.PENDING);
            return r;
        });

        LocalDateTime tomorrow = LocalDateTime.now().plusDays(1);
        LocalDateTime reservationTime = LocalDateTime.of(
            tomorrow.toLocalDate(),
            LocalTime.of(19, 0)
        );
        
        ReservationRequestDTO request = new ReservationRequestDTO();
        request.setRestaurantId(1L);
        request.setTableId(1L);
        request.setReservationTime(reservationTime);
        request.setGuests(2);

        ReservationDTO result = reservationService.createReservation(request, currentUser);
        assertNotNull(result);
        verify(customerRepository, times(1)).save(any(Customer.class));
        verify(reservationRepository, times(1)).save(any(Reservation.class));
    }

    /* ---------- 8. Confirm Booking - Success ---------- */
    @Test
    void confirmReservation_Success() {
        reservation.setStatus(ReservationStatus.PENDING);
        
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));
        when(reservationRepository.save(any(Reservation.class))).thenReturn(reservation);

        ReservationDTO result = reservationService.confirmReservation(1L);
        assertNotNull(result);
        assertEquals("CONFIRMED", result.getStatus());
        verify(reservationRepository, times(1)).save(reservation);
    }

    /* ---------- 9. Confirm Booking - Non-Pending Status ---------- */
    @Test
    void confirmReservation_NotPending() {
        reservation.setStatus(ReservationStatus.CONFIRMED);
        
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));

        assertThrows(ValidationException.class, () -> reservationService.confirmReservation(1L));
        verify(reservationRepository, never()).save(any());
    }

    /* ---------- 10. Complete Booking - Success ---------- */
    @Test
    void completeReservation_Success() {
        reservation.setStatus(ReservationStatus.CONFIRMED);
        
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));
        when(reservationRepository.save(any(Reservation.class))).thenReturn(reservation);

        ReservationDTO result = reservationService.completeReservation(1L);
        assertNotNull(result);
        assertEquals("COMPLETED", result.getStatus());
        verify(reservationRepository, times(1)).save(reservation);
    }

    /* ---------- 11. Complete Booking - Non-Confirmed Status ---------- */
    @Test
    void completeReservation_NotConfirmed() {
        reservation.setStatus(ReservationStatus.PENDING);
        
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));

        assertThrows(ValidationException.class, () -> reservationService.completeReservation(1L));
        verify(reservationRepository, never()).save(any());
    }

    /* ---------- 12. Cancel Reservation - Success ---------- */
    @Test
    void cancelReservation_Success() {
        reservation.setStatus(ReservationStatus.PENDING);
        
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));
        when(reservationRepository.save(any(Reservation.class))).thenReturn(reservation);

        assertDoesNotThrow(() -> reservationService.cancelReservation(1L));
        verify(reservationRepository, times(1)).save(reservation);
    }

    /* ---------- 13. Cancel Reservation - Cancelled ---------- */
    @Test
    void cancelReservation_AlreadyCancelled() {
        reservation.setStatus(ReservationStatus.CANCELLED);
        
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));

        assertThrows(ValidationException.class, () -> reservationService.cancelReservation(1L));
        verify(reservationRepository, never()).save(any());
    }

    /* ---------- 14. Get Booking Details - Success ---------- */
    @Test
    void getReservationById_Success() {
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));

        ReservationDTO result = reservationService.getReservationById(1L);
        assertNotNull(result);
        assertEquals(1L, result.getId());
    }

    /* ---------- 15. Get Booking Details - Does Not Exist ---------- */
    @Test
    void getReservationById_NotFound() {
        when(reservationRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> reservationService.getReservationById(999L));
    }

    /* ---------- 16. Get Customer Reservations - By Customer ID ---------- */
    @Test
    void getCustomerReservations_Success() {
        when(reservationRepository.findByCustomerId(1L)).thenReturn(List.of(reservation));

        List<ReservationDTO> results = reservationService.getCustomerReservations(1L);
        assertNotNull(results);
        assertEquals(1, results.size());
        assertEquals(1L, results.get(0).getId());
    }

    /* ---------- 17. Get Customer Reservations - By Username ---------- */
    @Test
    void getCustomerReservationsByUsername_Success() {
        when(customerRepository.findByEmail(eq("testuser@example.com"))).thenReturn(Optional.of(customer));
        when(reservationRepository.findByCustomerId(1L)).thenReturn(List.of(reservation));

        List<ReservationDTO> results = reservationService.getCustomerReservationsByUsername("testuser");
        assertNotNull(results);
        assertEquals(1, results.size());
    }

    /* ---------- 18. Get Customer Booking - Customer Does Not Exist ---------- */
    @Test
    void getCustomerReservationsByUsername_CustomerNotFound() {
        when(customerRepository.findByEmail(eq("testuser@example.com"))).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, 
                () -> reservationService.getCustomerReservationsByUsername("testuser"));
    }

    /* ---------- 19. Find Overlapping Reservations ---------- */
    @Test
    void findOverlappingReservations_Success() {
        LocalDateTime startTime = LocalDateTime.now().plusHours(1);
        LocalDateTime endTime = LocalDateTime.now().plusHours(3);
        
        when(reservationRepository.findOverlappingReservations(eq(1L), eq(startTime), eq(endTime)))
                .thenReturn(List.of(reservation));

        List<Reservation> results = reservationService.findOverlappingReservations(1L, startTime, endTime);
        assertNotNull(results);
        assertEquals(1, results.size());
        assertEquals(1L, results.get(0).getId());
    }

    /* ---------- 20. Create Booking - Invalid Number of Guests ---------- */
    @Test
    void createReservation_InvalidGuests() {
        when(tableRepository.findById(1L)).thenReturn(Optional.of(t1));
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant1));
        when(customerRepository.findByEmail(eq("testuser@example.com"))).thenReturn(Optional.of(customer));
        when(reservationRepository.findOverlappingReservations(eq(1L), any(), any())).thenReturn(List.of());

        LocalDateTime tomorrow = LocalDateTime.now().plusDays(1);
        LocalDateTime reservationTime = LocalDateTime.of(
            tomorrow.toLocalDate(),
            LocalTime.of(19, 0)
        );
        
        ReservationRequestDTO request = new ReservationRequestDTO();
        request.setRestaurantId(1L);
        request.setTableId(1L);
        request.setReservationTime(reservationTime);
        request.setGuests(0);

        assertThrows(ValidationException.class,
                () -> reservationService.createReservation(request, currentUser));
    }

    /* ---------- 21. Create Booking - Before Business Hours ---------- */
    @Test
    void createReservation_BeforeOpeningHours() {
        when(tableRepository.findById(1L)).thenReturn(Optional.of(t1));
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant1));
        when(customerRepository.findByEmail(eq("testuser@example.com"))).thenReturn(Optional.of(customer));
        when(reservationRepository.findOverlappingReservations(eq(1L), any(), any())).thenReturn(List.of());
        when(reservationRepository.save(any())).thenReturn(reservation);

        LocalDateTime tomorrow = LocalDateTime.now().plusDays(1);
        LocalDateTime beforeOpening = LocalDateTime.of(
            tomorrow.toLocalDate(),
            LocalTime.of(17, 30)
        );
        
        ReservationRequestDTO request = new ReservationRequestDTO();
        request.setRestaurantId(1L);
        request.setTableId(1L);
        request.setReservationTime(beforeOpening);
        request.setGuests(2);

        assertThrows(ValidationException.class,
                () -> reservationService.createReservation(request, currentUser));
    }
}