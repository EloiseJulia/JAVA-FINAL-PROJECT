package com.restaurant.reservation_api;

import com.restaurant.reservation_api.dto.request.CreateReservationRequest;
import com.restaurant.reservation_api.exception.BusinessException;
import com.restaurant.reservation_api.exception.ConflictException;
import com.restaurant.reservation_api.model.*;
import com.restaurant.reservation_api.repository.CustomerRepository;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.repository.RestaurantRepository;
import com.restaurant.reservation_api.repository.TableRepository;
import com.restaurant.reservation_api.service.ReservationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

	@Mock
	private ReservationRepository reservationRepository;

	@Mock
	private CustomerRepository customerRepository;

	@Mock
	private TableRepository tableRepository;

	@Mock
	private RestaurantRepository restaurantRepository;

	@InjectMocks
	private ReservationService reservationService;

	private Customer customer;
	private RestaurantTable table;
	private Restaurant restaurant;

	@BeforeEach
	void setUp() {
		customer = new Customer();
		customer.setId(1L);
		customer.setFullName("John Doe");
		customer.setEmail("john@example.com");

		restaurant = new Restaurant();
		restaurant.setId(1L);
		restaurant.setOpeningTime(LocalTime.of(11, 0));
		restaurant.setClosingTime(LocalTime.of(23, 0));

		table = new RestaurantTable();
		table.setId(1L);
		table.setCapacity(4);
		table.setTableNumber("T1");
		table.setRestaurant(restaurant);
	}

	@Test
	void shouldCreateReservationSuccessfully() {
		CreateReservationRequest request = new CreateReservationRequest(
				LocalDate.now().plusDays(1),
				LocalTime.of(19, 0),
				4,
				1L,
				1L);

		when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
		when(tableRepository.findById(1L)).thenReturn(Optional.of(table));
		when(reservationRepository.findActiveReservationsForTable(anyLong(), any(LocalDate.class)))
				.thenReturn(Collections.emptyList());
		when(reservationRepository.save(any(Reservation.class)))
				.thenAnswer(invocation -> {
					Reservation reservation = invocation.getArgument(0);
					reservation.setId(1L);
					reservation.setCreatedAt(LocalDateTime.now());
					reservation.setStatus(ReservationStatus.CONFIRMED);
					return reservation;
				});

		// Act
		var response = reservationService.createReservation(request);

		// Assert
		assertNotNull(response);
		assertEquals(4, response.numberOfGuests());
		assertEquals("CONFIRMED", response.status());
		verify(reservationRepository, times(1)).save(any(Reservation.class));
	}

	@Test
	void shouldThrowExceptionWhenTableAlreadyBooked() {
		CreateReservationRequest request = new CreateReservationRequest(
				LocalDate.now().plusDays(1),
				LocalTime.of(19, 0),
				4,
				1L,
				1L);

		when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
		when(tableRepository.findById(1L)).thenReturn(Optional.of(table));

		// Simulate a conflicting reservation
		Reservation existingReservation = new Reservation();
		existingReservation.setReservationTime(LocalTime.of(19, 0));
		existingReservation.setStatus(ReservationStatus.CONFIRMED);

		when(reservationRepository.findActiveReservationsForTable(anyLong(), any(LocalDate.class)))
				.thenReturn(Collections.singletonList(existingReservation));

		// Act & Assert
		assertThrows(ConflictException.class, () -> {
			reservationService.createReservation(request);
		});
	}

	@Test
	void shouldThrowExceptionWhenExceedingTableCapacity() {
		CreateReservationRequest request = new CreateReservationRequest(
				LocalDate.now().plusDays(1),
				LocalTime.of(19, 0),
				10,
				1L,
				1L);

		when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
		when(tableRepository.findById(1L)).thenReturn(Optional.of(table));

		// Act & Assert
		assertThrows(ConflictException.class, () -> {
			reservationService.createReservation(request);
		});

		// Verify that findActiveReservationsForTable was not called
		verify(reservationRepository, never()).findActiveReservationsForTable(anyLong(), any(LocalDate.class));
	}

	@Test
	void shouldThrowExceptionWhenBookingInPast() {
		CreateReservationRequest request = new CreateReservationRequest(
				LocalDate.now().minusDays(1),
				LocalTime.of(19, 0),
				4,
				1L,
				1L);

		// Act & Assert
		assertThrows(BusinessException.class, () -> {
			reservationService.createReservation(request);
		});

		// Verify that no repository methods are called
		verify(customerRepository, never()).findById(anyLong());
		verify(tableRepository, never()).findById(anyLong());
		verify(reservationRepository, never()).findActiveReservationsForTable(anyLong(), any(LocalDate.class));
	}

	@Test
	void shouldCancelReservationSuccessfully() {

		Reservation reservation = new Reservation();
		reservation.setId(1L);
		reservation.setStatus(ReservationStatus.CONFIRMED);
		reservation.setCustomer(customer);
		reservation.setTable(table);
		reservation.setReservationDate(LocalDate.now().plusDays(1));
		reservation.setReservationTime(LocalTime.of(19, 0));
		reservation.setCreatedAt(LocalDateTime.now());

		when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));
		when(reservationRepository.save(any(Reservation.class)))
				.thenAnswer(invocation -> {
					Reservation savedReservation = invocation.getArgument(0);
					savedReservation.setUpdatedAt(LocalDateTime.now());
					savedReservation.setStatus(ReservationStatus.CANCELLED);
					return savedReservation;
				});

		// Act
		var response = reservationService.cancelReservation(1L);

		// Assert
		assertNotNull(response);
		assertEquals("CANCELLED", response.status());
		verify(reservationRepository, times(1)).save(any(Reservation.class));
	}

	@Test
	void shouldThrowExceptionWhenCancellingCompletedReservation() {

		Reservation reservation = new Reservation();
		reservation.setId(1L);
		reservation.setStatus(ReservationStatus.COMPLETED);
		reservation.setCustomer(customer);
		reservation.setTable(table);
		reservation.setCreatedAt(LocalDateTime.now());

		when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));

		// Act & Assert
		assertThrows(ConflictException.class, () -> {
			reservationService.cancelReservation(1L);
		});
	}

	@Test
	void shouldThrowExceptionWhenCancellingAlreadyCancelledReservation() {

		Reservation reservation = new Reservation();
		reservation.setId(1L);
		reservation.setStatus(ReservationStatus.CANCELLED);
		reservation.setCustomer(customer);
		reservation.setTable(table);
		reservation.setCreatedAt(LocalDateTime.now());

		when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));

		// Act & Assert
		assertThrows(ConflictException.class, () -> {
			reservationService.cancelReservation(1L);
		});
	}
}