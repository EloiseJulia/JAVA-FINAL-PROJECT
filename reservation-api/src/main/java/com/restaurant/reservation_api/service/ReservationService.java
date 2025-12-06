package com.restaurant.reservation_api.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.restaurant.reservation_api.dto.request.ReservationRequest;
import com.restaurant.reservation_api.dto.response.ReservationResponse;
import com.restaurant.reservation_api.exception.ConflictException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.exception.ValidationException;
import com.restaurant.reservation_api.model.Customer;
import com.restaurant.reservation_api.model.Reservation;
import com.restaurant.reservation_api.model.ReservationStatus;
import com.restaurant.reservation_api.model.Restaurant;
import com.restaurant.reservation_api.model.RestaurantTable;
import com.restaurant.reservation_api.repository.CustomerRepository;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.repository.RestaurantRepository;
import com.restaurant.reservation_api.repository.RestaurantTableRepository;
import com.restaurant.reservation_api.util.ReservationConstants;

@Service
public class ReservationService {

    @Autowired private ReservationRepository reservationRepo;
    @Autowired private CustomerRepository customerRepo;
    @Autowired private RestaurantTableRepository tableRepo;
    @Autowired private RestaurantRepository restaurantRepo;

    public ReservationResponse createReservation(ReservationRequest request) {
        validateReservationRequest(request);
        
        Customer customer = findCustomer(request.getCustomerId());
        RestaurantTable table = findAvailableTable(request);
        
        Reservation reservation = createNewReservation(request, customer, table);
        Reservation saved = reservationRepo.save(reservation);
        return toResponse(saved);
    }

    private void validateReservationRequest(ReservationRequest request) {
        LocalDateTime reservationDateTime = LocalDateTime.of(request.getDate(), request.getTime());
        LocalDateTime now = LocalDateTime.now();
        
        if (reservationDateTime.isBefore(now)) {
            throw new ValidationException(
                String.format("Cannot create reservation for past date/time. Requested: %s, Current: %s",
                    reservationDateTime, now)
            );
        }
    }

    private Customer findCustomer(Long customerId) {
        return customerRepo.findById(customerId)
            .orElseThrow(() -> new ResourceNotFoundException("Customer", customerId));
    }

    private RestaurantTable findAvailableTable(ReservationRequest request) {
        Restaurant restaurant = findRestaurant(request.getRestaurantId());
        validateOpeningHours(restaurant, request.getTime());
        
        List<RestaurantTable> allTables = tableRepo.findByRestaurantId(request.getRestaurantId());
        List<RestaurantTable> sortedTables = sortTablesByCapacityFit(allTables, request.getGuestCount());
      
        return sortedTables.stream()
            .filter(table -> isTableSuitable(request, table))
            .findFirst()
            .orElseThrow(() -> new ConflictException(
                String.format("No available tables found for restaurant ID %d at %s %s for %d guests",
                    request.getRestaurantId(), request.getDate(), request.getTime(), request.getGuestCount())
            ));
    }
    
    private Restaurant findRestaurant(Long restaurantId) {
        return restaurantRepo.findById(restaurantId)
            .orElseThrow(() -> new ResourceNotFoundException("Restaurant", restaurantId));
    }
    
    private List<RestaurantTable> sortTablesByCapacityFit(List<RestaurantTable> tables, Integer guestCount) {
        Comparator<RestaurantTable> comparator = (t1, t2) -> {
            int diff1 = t1.getCapacity() - guestCount;
            int diff2 = t2.getCapacity() - guestCount;
            
            // Both tables too small - equal priority
            if (diff1 < 0 && diff2 < 0) return 0;
            // t1 too small, t2 fits - prefer t2
            if (diff1 < 0) return 1;
            // t2 too small, t1 fits - prefer t1
            if (diff2 < 0) return -1;
            // Both fit - prefer smaller capacity (closer match)
            return Integer.compare(diff1, diff2);
        };
        
        return tables.stream()
            .sorted(comparator)
            .collect(Collectors.toList());
    }

    private boolean isTableSuitable(ReservationRequest request, RestaurantTable table) {
        validateTableCapacity(table, request.getGuestCount());
        return !isTableBooked(table, request.getDate(), request.getTime());
    }

    private void validateTableCapacity(RestaurantTable table, Integer guestCount) {
        if (table.getCapacity() < guestCount) {
            throw new ValidationException(
                String.format("Table %s (capacity: %d) cannot accommodate %d guests. Please select a larger table.",
                    table.getTableNumber(), table.getCapacity(), guestCount)
            );
        }
    }

    private void validateOpeningHours(Restaurant restaurant, LocalTime reservationTime) {
        LocalTime opening = restaurant.getOpeningTime();
        LocalTime closing = restaurant.getClosingTime();
        
        boolean withinHours;
        if (opening.isBefore(closing)) {
            // Normal hours (e.g., 10:00 - 22:00)
            withinHours = !reservationTime.isBefore(opening) && !reservationTime.isAfter(closing);
        } else {
            // Overnight hours (e.g., 22:00 - 02:00)
            withinHours = !reservationTime.isBefore(opening) || !reservationTime.isAfter(closing);
        }
        
        if (!withinHours) {
            throw new ValidationException(
                String.format("Reservation time %s is outside restaurant operating hours (%s - %s). " +
                    "Please select a time within the restaurant's opening hours.",
                    reservationTime, opening, closing)
            );
        }
    }

    private boolean isTableBooked(RestaurantTable table, LocalDate date, LocalTime time) {
        List<Reservation> existing = reservationRepo.findByDateAndTimeAndTableAndStatus(
            date, time, table.getId(), ReservationConstants.ACTIVE_RESERVATION_STATUSES
        );
        
        return !existing.isEmpty();
    }

    private Reservation createNewReservation(ReservationRequest request, Customer customer, RestaurantTable table) {
        Reservation reservation = new Reservation();
        reservation.setCustomer(customer);
        reservation.setTable(table);
        reservation.setReservationDate(request.getDate());
        reservation.setReservationTime(request.getTime());
        reservation.setGuestCount(request.getGuestCount());
        reservation.setStatus(ReservationStatus.PENDING);
        return reservation;
    }


    public ReservationResponse getReservationById(Long id) {
        Reservation reservation = reservationRepo.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Reservation", id));
        return toResponse(reservation);
    }
    
    public List<ReservationResponse> getCustomerReservations(Long customerId) {
        List<Reservation> reservations = reservationRepo.findByCustomerIdOrderByReservationDateDescReservationTimeDesc(customerId);
        return reservations.stream()
            .map(this::toResponse)
            .collect(Collectors.toList());
    }
    
    public void cancelReservation(Long id) {
        Reservation reservation = findReservation(id);
        validateCancellationAllowed(reservation);
        
        reservation.setStatus(ReservationStatus.CANCELLED);
        reservationRepo.save(reservation);
    }
    
    private Reservation findReservation(Long id) {
        return reservationRepo.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Reservation", id));
    }
    
    private void validateCancellationAllowed(Reservation reservation) {
        ReservationStatus status = reservation.getStatus();
        
        if (status == ReservationStatus.CANCELLED) {
            throw new ConflictException(
                String.format("Reservation ID %d is already cancelled and cannot be cancelled again.",
                    reservation.getId())
            );
        }
        
        if (status == ReservationStatus.COMPLETED) {
            throw new ConflictException(
                String.format("Cannot cancel reservation ID %d because it has already been completed.",
                    reservation.getId())
            );
        }
    }
    
    public ReservationResponse toResponse(Reservation reservation) {
        ReservationResponse response = new ReservationResponse();
        response.setId(reservation.getId());
        response.setReservationDate(reservation.getReservationDate());
        response.setReservationTime(reservation.getReservationTime());
        response.setGuestCount(reservation.getGuestCount());
        response.setStatus(reservation.getStatus().name());
        
        response.setCustomerId(reservation.getCustomer().getId());
        response.setCustomerName(reservation.getCustomer().getName());
        
        response.setTableId(reservation.getTable().getId());
        response.setTableNumber(reservation.getTable().getTableNumber());
        response.setTableCapacity(reservation.getTable().getCapacity());
        
        return response;
    }
}
