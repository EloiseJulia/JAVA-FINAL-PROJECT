package com.restaurant.reservation_api.service;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.restaurant.reservation_api.dto.ReservationRequest;
import com.restaurant.reservation_api.entity.Customer;
import com.restaurant.reservation_api.entity.Reservation;
import com.restaurant.reservation_api.entity.Restaurant;
import com.restaurant.reservation_api.entity.TableEntity;
import com.restaurant.reservation_api.exception.BusinessRuleException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.repository.CustomerRepository;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.repository.RestaurantRepository;
import com.restaurant.reservation_api.repository.TableRepository;

@Service
public class ReservationService {

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private TableRepository tableRepository;
    
    @Autowired
    private RestaurantRepository restaurantRepository;

    @Autowired
    private CustomerRepository customerRepository;

    // Assumed reservation slot duration (90 minutes)
    private static final long RESERVATION_DURATION_MINUTES = 90;

    @Transactional
    public Reservation createReservation(ReservationRequest request) {
        
        TableEntity table = tableRepository.findById(request.getTableId())
                .orElseThrow(() -> new ResourceNotFoundException("Table not found with id: " + request.getTableId()));
        
        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + request.getCustomerId()));
        
        // Fetch restaurant via table to ensure consistency
        Restaurant restaurant = table.getRestaurant(); 
        LocalDateTime reservationTime = request.getReservationTime();

        // 1. Business Rule: Capacity validation (guests <= table capacity)
        if (request.getGuests() > table.getCapacity()) {
            throw new BusinessRuleException("Reservation guests (" + request.getGuests() + ") exceed table capacity (" + table.getCapacity() + ").");
        }

        // 2. Business Rule: Check operating hours (Reservation must start and end within operating hours)
        checkOperatingHours(restaurant, reservationTime);
        
        // 3. Business Rule: Check double-booking
        if (!isTableAvailable(request.getTableId(), reservationTime)) {
             throw new BusinessRuleException("Table " + request.getTableId() + " is already booked at " + reservationTime + " for " + RESERVATION_DURATION_MINUTES + " minutes.");
        }
        
        Reservation newReservation = new Reservation();
        newReservation.setCustomer(customer);
        newReservation.setGuests(request.getGuests());
        newReservation.setReservationTime(reservationTime);
        newReservation.setTable(table);
        newReservation.setRestaurant(restaurant); 
        newReservation.setStatus(Reservation.ReservationStatus.PENDING);

        return reservationRepository.save(newReservation);
    }
    
    private void checkOperatingHours(Restaurant restaurant, LocalDateTime time) {
        LocalTime reservationLocalTime = time.toLocalTime();
        
        LocalTime openingTime = restaurant.getOpeningTime();
        LocalTime closingTime = restaurant.getClosingTime();
        
        // Estimated reservation end time
        LocalTime estimatedEndTime = reservationLocalTime.plusMinutes(RESERVATION_DURATION_MINUTES);

        // Check if reservation start is before opening or estimated end is after closing
        if (reservationLocalTime.isBefore(openingTime) || estimatedEndTime.isAfter(closingTime)) {
            throw new BusinessRuleException(
                "Reservation time is outside restaurant operating hours (" + 
                openingTime + " to " + closingTime + "). Estimated end time: " + estimatedEndTime
            );
        }
    }
    
    private boolean isTableAvailable(Long tableId, LocalDateTime proposedTime) {
        // Proposed reservation time slot: [proposedTime, proposedEndTime)
        LocalDateTime proposedStartTime = proposedTime;
        LocalDateTime proposedEndTime = proposedTime.plusMinutes(RESERVATION_DURATION_MINUTES);
        
        // Use the dedicated JPQL query for accurate overlap checking
        List<Reservation> overlappingReservations = reservationRepository.findOverlappingReservations(
            tableId, 
            proposedStartTime, 
            proposedEndTime
        );
        
        // Table is available if no conflicting reservations are found
        return overlappingReservations.isEmpty();
    }
    
    public Optional<Reservation> findReservationById(Long id) {
        return reservationRepository.findById(id);
    }

    public List<Reservation> findReservationsByRestaurant(Long restaurantId) {
         if (!restaurantRepository.existsById(restaurantId)) {
            throw new ResourceNotFoundException("Restaurant not found with id: " + restaurantId);
        }
        // Find upcoming reservations (next 1 year)
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime future = now.plusYears(1);
        return reservationRepository.findByRestaurantIdAndReservationTimeBetween(
            restaurantId, 
            now, 
            future
        );
    }

    @Transactional
    public Reservation updateReservationStatus(Long reservationId, Reservation.ReservationStatus newStatus) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with id: " + reservationId));
        
        // Simple status update (can be expanded with status transition logic)
        reservation.setStatus(newStatus);
        return reservationRepository.save(reservation);
    }
}