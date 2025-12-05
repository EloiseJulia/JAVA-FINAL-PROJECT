package com.restaurant.service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.restaurant.dto.request.CreateReservationRequest;
import com.restaurant.dto.response.AvailableTableResponse;
import com.restaurant.dto.response.ReservationResponse;
import com.restaurant.exception.CapacityExceededException;
import com.restaurant.exception.DoubleBookingException;
import com.restaurant.exception.InvalidCancellationException;
import com.restaurant.exception.InvalidDateException;
import com.restaurant.exception.InvalidTimeException;
import com.restaurant.exception.NoAvailableTableException;
import com.restaurant.exception.ResourceNotFoundException;
import com.restaurant.model.Customer;
import com.restaurant.model.Reservation;
import com.restaurant.model.ReservationStatus;
import com.restaurant.model.Restaurant;
import com.restaurant.model.RestaurantTable;
import com.restaurant.repository.CustomerRepository;
import com.restaurant.repository.ReservationRepository;
import com.restaurant.repository.RestaurantRepository;
import com.restaurant.repository.RestaurantTableRepository;

@Service
public class ReservationService {
    private final ReservationRepository reservationRepository;
    private final CustomerRepository customerRepository;
    private final RestaurantRepository restaurantRepository;
    private final RestaurantTableRepository restaurantTableRepository;
    private final RestaurantService restaurantService;

    @Autowired
    public ReservationService(ReservationRepository reservationRepository, CustomerRepository customerRepository,
                              RestaurantRepository restaurantRepository, RestaurantTableRepository restaurantTableRepository,
                              RestaurantService restaurantService) {
        this.reservationRepository = reservationRepository;
        this.customerRepository = customerRepository;
        this.restaurantRepository = restaurantRepository;
        this.restaurantTableRepository = restaurantTableRepository;
        this.restaurantService = restaurantService;
    }

    @Transactional
    public ReservationResponse createReservation(CreateReservationRequest request) {
        // Validate inputs
        validateReservationRequest(request);

        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id " + request.getCustomerId()));
        Restaurant restaurant = restaurantRepository.findById(request.getRestaurantId())
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with id " + request.getRestaurantId()));

        // Validate business rules
        validateDateNotPast(request.getDate());
        validateWithinOpeningHours(restaurant, request.getDate(), request.getStartTime());

        // Find available table (auto-assign smallest fitting, only capacity filter; overlap checked after)
        RestaurantTable availableTable = findAvailableTable(request.getRestaurantId(), request.getDate(), request.getStartTime(), request.getGuests());
        if (availableTable == null) {
            throw new NoAvailableTableException("No table available for " + request.getGuests() + " guests on " + request.getDate() + " at " + request.getStartTime());
        }

        // Check for conflicts (time overlap with active reservations)
        List<Reservation> reservationsOnDate = reservationRepository.findByTableIdAndDate(availableTable.getId(), request.getDate());
        LocalTime proposedEnd = request.getStartTime().plusMinutes(Reservation.DURATION_MINUTES);
        for (Reservation r : reservationsOnDate) {
            if (r.getStatus() != ReservationStatus.CANCELLED && r.getStatus() != ReservationStatus.COMPLETED) {
                LocalTime rEnd = r.getStartTime().plusMinutes(Reservation.DURATION_MINUTES);
                if (r.getStartTime().isBefore(proposedEnd) && request.getStartTime().isBefore(rEnd)) {
                    throw new DoubleBookingException("Table " + availableTable.getNumber() + " is already booked at that time");
                }
            }
        }

        Reservation reservation = new Reservation(customer, availableTable, request.getDate(), request.getStartTime(), request.getGuests());
        reservation.setStatus(ReservationStatus.CONFIRMED); // Auto-confirm
        Reservation saved = reservationRepository.save(reservation);
        return mapToResponse(saved);
    }

    public List<AvailableTableResponse> getAvailability(Long restaurantId, LocalDate date) {
        if (!restaurantRepository.existsById(restaurantId)) {
            throw new ResourceNotFoundException("Restaurant not found with id " + restaurantId);
        }
        List<RestaurantTable> tables = restaurantTableRepository.findByRestaurantId(restaurantId);
        List<AvailableTableResponse> available = tables.stream()
                .filter(t -> isTableAvailable(t, date))  // 保持日期级可用检查
                .map(t -> new AvailableTableResponse(t.getId(), t.getNumber(), t.getCapacity()))
                .sorted(Comparator.comparing(AvailableTableResponse::getCapacity))
                .collect(Collectors.toList());
        return available;
    }

    public ReservationResponse getReservation(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with id " + id));
        return mapToResponse(reservation);
    }

    @Transactional
    public void cancelReservation(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with id " + id));
        if (reservation.getStatus() == ReservationStatus.CANCELLED || reservation.getStatus() == ReservationStatus.COMPLETED) {
            throw new InvalidCancellationException("Cannot cancel a " + reservation.getStatus() + " reservation");
        }
        reservation.setStatus(ReservationStatus.CANCELLED);
        reservationRepository.save(reservation);
    }

    public List<ReservationResponse> getCustomerReservations(Long customerId) {
        if (!customerRepository.existsById(customerId)) {
            throw new ResourceNotFoundException("Customer not found with id " + customerId);
        }
        List<Reservation> reservations = reservationRepository.findByCustomerId(customerId);
        return reservations.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    private void validateReservationRequest(CreateReservationRequest request) {
        if (request.getGuests() > 20) { // Arbitrary max
            throw new CapacityExceededException("Too many guests: " + request.getGuests());
        }
    }

    private void validateDateNotPast(LocalDate date) {
        if (date.isBefore(LocalDate.now())) {
            throw new InvalidDateException("Cannot book for past dates");
        }
    }

    private void validateWithinOpeningHours(Restaurant restaurant, LocalDate date, LocalTime startTime) {
        LocalTime endTime = startTime.plusMinutes(Reservation.DURATION_MINUTES + Reservation.BUFFER_MINUTES);
        if (startTime.isBefore(restaurant.getOpeningTime()) || endTime.isAfter(restaurant.getClosingTime())) {
            throw new InvalidTimeException("Reservation time outside opening hours: " + restaurant.getOpeningTime() + " - " + restaurant.getClosingTime());
        }
    }

    private RestaurantTable findAvailableTable(Long restaurantId, LocalDate date, LocalTime startTime, Integer guests) {
        // 只过滤容量（重叠在后续检查）；移除 isTableAvailable 过滤，避免日期级阻塞
        List<RestaurantTable> tables = restaurantTableRepository.findByRestaurantId(restaurantId).stream()
                .filter(t -> t.getCapacity() >= guests)
                .sorted(Comparator.comparing(RestaurantTable::getCapacity))
                .collect(Collectors.toList());
        return tables.isEmpty() ? null : tables.get(0);  // 选最小容量匹配
    }

    private boolean isTableAvailable(RestaurantTable table, LocalDate date) {
        List<Reservation> reservationsOnDate = reservationRepository.findByTableIdAndDate(table.getId(), date);
        return reservationsOnDate.stream()
                .noneMatch(r -> r.getStatus() != ReservationStatus.CANCELLED && r.getStatus() != ReservationStatus.COMPLETED);
    }

    private ReservationResponse mapToResponse(Reservation reservation) {
        return new ReservationResponse(reservation.getId(), reservation.getCustomer().getId(), reservation.getTable().getId(),
                reservation.getDate(), reservation.getStartTime(), reservation.getGuests(), reservation.getStatus());
    }
}