package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.exception.ConflictException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.exception.ValidationException;
import com.restaurant.reservation_api.entity.Customer;
import com.restaurant.reservation_api.entity.Reservation;
import com.restaurant.reservation_api.entity.DiningTable;
import com.restaurant.reservation_api.entity.Restaurant;
import com.restaurant.reservation_api.enums.ReservationStatus;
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
    
    public Reservation createReservation(Long customerId, Integer tableId, 
                                        LocalDateTime reservationTime, 
                                        Byte peopleQuantity) {
        // Validate inputs
        validateReservationInputs(reservationTime, peopleQuantity);
        
        // Get customer and table
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", customerId));
        
        DiningTable table = tableRepository.findById(tableId)
                .orElseThrow(() -> new ResourceNotFoundException("Table", tableId));
        
        // Validate table capacity
        if (peopleQuantity > table.getTableCapacity()) {
            throw new ValidationException("Number of guests (" + peopleQuantity + 
                                         ") exceeds table capacity (" + table.getTableCapacity() + ")");
        }
        
        // Validate restaurant operating hours
        validateOperatingHours(table.getRestaurant(), reservationTime);
        
        // Check for conflicts
        LocalDateTime endTime = reservationTime.plusHours(2); // Assuming 2-hour reservation duration
        List<Reservation> conflicts = reservationRepository.findConflictingReservations(table, reservationTime, endTime);
        
        if (!conflicts.isEmpty()) {
            throw new ConflictException("Table is already booked for the requested time slot");
        }
        
        // Create reservation
        Reservation reservation = new Reservation();
        reservation.setReservationTime(reservationTime);
        reservation.setPeopleQuantity(peopleQuantity);
        reservation.setCustomer(customer);
        reservation.setDiningTable(table);
        reservation.setReservationStatus(ReservationStatus.PENDING);
        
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
        return reservationRepository.findByCustomerCustomerId(customerId);
    }
    
    public List<Reservation> getReservationsByRestaurant(Integer restaurantId) {
        return reservationRepository.findByDiningTableRestaurantRestaurantId(restaurantId);
    }
    
    public Reservation confirmReservation(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", reservationId));
        
        reservation.setReservationStatus(ReservationStatus.CONFIRMED);
        return reservationRepository.save(reservation);
    }
    
    public Reservation cancelReservation(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", reservationId));
        
        reservation.setReservationStatus(ReservationStatus.CANCELLED);
        return reservationRepository.save(reservation);
    }
    
    public Reservation completeReservation(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", reservationId));
        
        reservation.setReservationStatus(ReservationStatus.COMPLETED);
        return reservationRepository.save(reservation);
    }
    
    public void deleteReservation(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", reservationId));
        
        if (reservation.getReservationStatus() == ReservationStatus.PENDING || 
            reservation.getReservationStatus() == ReservationStatus.CONFIRMED) {
            throw new ConflictException("Cannot delete active reservation. Please cancel it first.");
        }
        
        reservationRepository.delete(reservation);
    }
    
    public List<Reservation> checkTableAvailability(Integer tableId, LocalDateTime startTime, LocalDateTime endTime) {
        DiningTable table = tableRepository.findById(tableId)
                .orElseThrow(() -> new ResourceNotFoundException("Table", tableId));
        
        return reservationRepository.findConflictingReservations(table, startTime, endTime);
    }
    
    public boolean isTableAvailable(Integer tableId, LocalDateTime startTime, LocalDateTime endTime) {
        List<Reservation> conflicts = checkTableAvailability(tableId, startTime, endTime);
        return conflicts.isEmpty();
    }
    
    public List<Reservation> getOverdueReservations() {
        return reservationRepository.findOverdueReservations(LocalDateTime.now());
    }
    
    private void validateReservationInputs(LocalDateTime reservationTime, Byte peopleQuantity) {
        if (reservationTime == null) {
            throw new ValidationException("Reservation time is required");
        }
        
        if (peopleQuantity == null || peopleQuantity < 1) {
            throw new ValidationException("Number of guests must be at least 1");
        }
        
        // Check if reservation is in the past
        if (reservationTime.isBefore(LocalDateTime.now())) {
            throw new ValidationException("Cannot make reservation in the past");
        }
    }
    
    private void validateOperatingHours(Restaurant restaurant, LocalDateTime reservationTime) {
        // Check if reservation starts during operating hours
        if (reservationTime.toLocalTime().isBefore(restaurant.getOpenTime()) ||
            reservationTime.toLocalTime().isAfter(restaurant.getCloseTime())) {
            throw new ValidationException("Reservation time must be within restaurant operating hours: " +
                                         restaurant.getOpenTime() + " - " + restaurant.getCloseTime());
        }
    }
}