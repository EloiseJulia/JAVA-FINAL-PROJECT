package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.exception.ConflictException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.exception.ValidationException;
import com.restaurant.reservation_api.model.Customer;
import com.restaurant.reservation_api.model.Reservation;
import com.restaurant.reservation_api.model.RestaurantTable;
import com.restaurant.reservation_api.repository.CustomerRepository;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.repository.RestaurantTableRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ReservationService {
    
    private final ReservationRepository reservationRepository;
    private final CustomerRepository customerRepository;
    private final RestaurantTableRepository tableRepository;
    
    @Autowired
    public ReservationService(ReservationRepository reservationRepository,
                            CustomerRepository customerRepository,
                            RestaurantTableRepository tableRepository) {
        this.reservationRepository = reservationRepository;
        this.customerRepository = customerRepository;
        this.tableRepository = tableRepository;
    }
    
    public Reservation createReservation(Long customerId, Long tableId, 
                                        LocalDateTime reservationTime, 
                                        Integer duration, 
                                        Integer numberOfGuests,
                                        String specialRequests) {
        // Validate inputs
        validateReservationInputs(reservationTime, duration, numberOfGuests);
        
        // Get customer and table
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", customerId));
        
        RestaurantTable table = tableRepository.findById(tableId)
                .orElseThrow(() -> new ResourceNotFoundException("Table", tableId));
        
        // Validate table capacity
        if (numberOfGuests > table.getCapacity()) {
            throw new ValidationException("Number of guests (" + numberOfGuests + 
                                         ") exceeds table capacity (" + table.getCapacity() + ")");
        }
        
        // Validate restaurant operating hours
        validateOperatingHours(table.getRestaurant(), reservationTime, duration);
        
        // Check for conflicts
        LocalDateTime endTime = reservationTime.plusMinutes(duration);
        List<Reservation> conflicts = reservationRepository.findConflictingReservations(table, reservationTime, endTime);
        
        if (!conflicts.isEmpty()) {
            throw new ConflictException("Table is already booked for the requested time slot");
        }
        
        // Create reservation
        Reservation reservation = new Reservation(reservationTime, duration, numberOfGuests, customer, table);
        if (specialRequests != null && !specialRequests.trim().isEmpty()) {
            reservation.setSpecialRequests(specialRequests.trim());
        }
        
        return reservationRepository.save(reservation);
    }
    
    public List<Reservation> getAllReservations() {
        return reservationRepository.findAll();
    }
    
    public Reservation getReservationById(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", id));
    }
    
    public List<Reservation> getReservationsByCustomer(Long customerId) {
        customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", customerId));
        return reservationRepository.findByCustomerId(customerId);
    }
    
    public List<Reservation> getReservationsByRestaurant(Long restaurantId) {
        return reservationRepository.findByTableRestaurantId(restaurantId);
    }
    
    public Reservation confirmReservation(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", reservationId));
        
        reservation.confirm();
        return reservationRepository.save(reservation);
    }
    
    public Reservation cancelReservation(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", reservationId));
        
        reservation.cancel();
        return reservationRepository.save(reservation);
    }
    
    public Reservation completeReservation(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", reservationId));
        
        reservation.complete();
        return reservationRepository.save(reservation);
    }
    
    public void deleteReservation(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", reservationId));
        
        if (reservation.isActive()) {
            throw new ConflictException("Cannot delete active reservation. Please cancel it first.");
        }
        
        reservationRepository.delete(reservation);
    }
    
    public List<Reservation> checkTableAvailability(Long tableId, LocalDateTime startTime, LocalDateTime endTime) {
        RestaurantTable table = tableRepository.findById(tableId)
                .orElseThrow(() -> new ResourceNotFoundException("Table", tableId));
        
        return reservationRepository.findConflictingReservations(table, startTime, endTime);
    }
    
    public boolean isTableAvailable(Long tableId, LocalDateTime startTime, LocalDateTime endTime) {
        List<Reservation> conflicts = checkTableAvailability(tableId, startTime, endTime);
        return conflicts.isEmpty();
    }
    
    public List<Reservation> getOverdueReservations() {
        return reservationRepository.findOverdueReservations(LocalDateTime.now());
    }
    
    private void validateReservationInputs(LocalDateTime reservationTime, Integer duration, Integer numberOfGuests) {
        if (reservationTime == null) {
            throw new ValidationException("Reservation time is required");
        }
        
        if (duration == null || duration < 30) {
            throw new ValidationException("Duration must be at least 30 minutes");
        }
        
        if (numberOfGuests == null || numberOfGuests < 1) {
            throw new ValidationException("Number of guests must be at least 1");
        }
        
        // Check if reservation is in the past
        if (reservationTime.isBefore(LocalDateTime.now())) {
            throw new ValidationException("Cannot make reservation in the past");
        }
    }
    
    private void validateOperatingHours(com.restaurant.reservation_api.model.Restaurant restaurant, 
                                      LocalDateTime reservationTime, Integer duration) {
        LocalDateTime endTime = reservationTime.plusMinutes(duration);
        
        // Check if reservation starts during operating hours
        if (reservationTime.toLocalTime().isBefore(restaurant.getOpeningTime()) ||
            reservationTime.toLocalTime().isAfter(restaurant.getClosingTime())) {
            throw new ValidationException("Reservation time must be within restaurant operating hours: " +
                                         restaurant.getOpeningTime() + " - " + restaurant.getClosingTime());
        }
        
        // Check if reservation ends during operating hours
        if (endTime.toLocalTime().isAfter(restaurant.getClosingTime())) {
            throw new ValidationException("Reservation end time exceeds restaurant closing time: " +
                                         restaurant.getClosingTime());
        }
    }
}