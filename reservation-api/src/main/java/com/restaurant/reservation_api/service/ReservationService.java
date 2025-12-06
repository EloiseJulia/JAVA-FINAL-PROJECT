package com.restaurant.reservation_api.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Arrays;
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

@Service
public class ReservationService {

    @Autowired private ReservationRepository reservationRepo;
    @Autowired private CustomerRepository customerRepo;
    @Autowired private RestaurantTableRepository tableRepo;
    @Autowired private RestaurantRepository restaurantRepo;

    public Reservation createReservation(ReservationRequest request) {
        validateReservationRequest(request);
        
        Customer customer = findCustomer(request.getCustomerId());
        RestaurantTable table = findAvailableTable(request);
        
        Reservation reservation = createNewReservation(request, customer, table);
        return reservationRepo.save(reservation);
    }

    private void validateReservationRequest(ReservationRequest request) {
        LocalDateTime reservationDateTime = LocalDateTime.of(request.getDate(), request.getTime());
        LocalDateTime now = LocalDateTime.now();
        
        if (reservationDateTime.isBefore(now)) {
            throw new ValidationException("Cannot book for past dates/times");
        }
    }

    private Customer findCustomer(Long customerId) {
        return customerRepo.findById(customerId)
            .orElseThrow(() -> new ResourceNotFoundException("Customer", customerId));
    }

    private RestaurantTable findAvailableTable(ReservationRequest request) {
        Restaurant restaurant = restaurantRepo.findById(request.getRestaurantId())
            .orElseThrow(() -> new ResourceNotFoundException("Restaurant", request.getRestaurantId()));
        
        // Validate opening hours before searching for tables
        validateOpeningHours(restaurant, request.getTime());
        
        List<RestaurantTable> allTables = tableRepo.findByRestaurantId(request.getRestaurantId());
        
        // Sort tables by capacity difference (prefer tables that match guest count closely)
        allTables.sort((t1, t2) -> {
            int diff1 = t1.getCapacity() - request.getGuestCount();
            int diff2 = t2.getCapacity() - request.getGuestCount();
            
            if (diff1 < 0 && diff2 < 0) return 0; 
            if (diff1 < 0) return 1; 
            if (diff2 < 0) return -1; 
            return Integer.compare(diff1, diff2); 
        });
      
        for (RestaurantTable table : allTables) {
            if (isTableSuitable(request, table)) {
                return table;
            }
        }
        
        throw new ConflictException("No available tables for the requested time");
    }

    private boolean isTableSuitable(ReservationRequest request, RestaurantTable table) {
        validateTableCapacity(table, request.getGuestCount());
        return !isTableBooked(table, request.getDate(), request.getTime());
    }

    private void validateTableCapacity(RestaurantTable table, Integer guestCount) {
        if (table.getCapacity() < guestCount) {
            throw new ValidationException(
                String.format("Table capacity (%d) is less than requested guest count (%d)", 
                    table.getCapacity(), guestCount)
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
                String.format("Reservation time %s is outside restaurant opening hours (%s - %s)", 
                    reservationTime, opening, closing)
            );
        }
    }

    private boolean isTableBooked(RestaurantTable table, LocalDate date, LocalTime time) {
        List<ReservationStatus> activeStatuses = Arrays.asList(
            ReservationStatus.PENDING, 
            ReservationStatus.CONFIRMED
        );
        
        List<Reservation> existing = reservationRepo.findByDateAndTimeAndTableAndStatus(
            date, time, table.getId(), activeStatuses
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
        Reservation reservation = reservationRepo.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Reservation", id));
        
        if (reservation.getStatus() == ReservationStatus.CANCELLED) {
            throw new ConflictException("Reservation is already cancelled");
        }
        
        if (reservation.getStatus() == ReservationStatus.COMPLETED) {
            throw new ConflictException("Cannot cancel a completed reservation");
        }
        
        reservation.setStatus(ReservationStatus.CANCELLED);
        reservationRepo.save(reservation);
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
