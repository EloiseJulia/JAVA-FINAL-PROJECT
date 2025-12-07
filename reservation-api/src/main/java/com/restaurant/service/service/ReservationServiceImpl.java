package com.restaurant.service;

import com.restaurant.dto.mapper.DtoMapper;
import com.restaurant.dto.request.CreateReservationRequest;
import com.restaurant.dto.response.ReservationResponse;
import com.restaurant.exception.ConflictException;
import com.restaurant.exception.ResourceNotFoundException;
import com.restaurant.exception.ValidationException;
import com.restaurant.model.Customer;
import com.restaurant.model.Reservation;
import com.restaurant.model.ReservationStatus;
import com.restaurant.model.Restaurant;
import com.restaurant.model.Table;
import com.restaurant.repository.CustomerRepository;
import com.restaurant.repository.ReservationRepository;
import com.restaurant.repository.RestaurantRepository;
import com.restaurant.repository.TableRepository;
import com.restaurant.util.Constants;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
@Transactional
public class ReservationServiceImpl implements ReservationService {
    
    private final ReservationRepository reservationRepository;
    private final CustomerRepository customerRepository;
    private final TableRepository tableRepository;
    private final RestaurantRepository restaurantRepository;
    
    public ReservationServiceImpl(
            ReservationRepository reservationRepository,
            CustomerRepository customerRepository,
            TableRepository tableRepository,
            RestaurantRepository restaurantRepository) {
        this.reservationRepository = reservationRepository;
        this.customerRepository = customerRepository;
        this.tableRepository = tableRepository;
        this.restaurantRepository = restaurantRepository;
    }
    
    @Override
    public ReservationResponse createReservation(CreateReservationRequest request) {
        Customer customer = customerRepository.findById(request.customerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer", request.customerId()));
        
        Table table = tableRepository.findById(request.tableId())
                .orElseThrow(() -> new ResourceNotFoundException("Table", request.tableId()));
        
        Restaurant restaurant = restaurantRepository.findById(request.restaurantId())
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant", request.restaurantId()));
        
        validateTableBelongsToRestaurant(table, restaurant);
        validateCapacity(table, request.numberOfGuests());
        validateReservationTime(request.reservationDate(), request.reservationTime());
        validateOpeningHours(restaurant, request.reservationTime());
        checkForTimeSlotConflict(table, request.reservationDate(), request.reservationTime());
        
        Reservation reservation = new Reservation(
                request.reservationDate(),
                request.reservationTime(),
                request.numberOfGuests(),
                customer,
                table
        );
        
        Reservation savedReservation = reservationRepository.save(reservation);
        return DtoMapper.toReservationResponse(savedReservation);
    }
    
    @Override
    @Transactional(readOnly = true)
    public ReservationResponse getReservationById(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", id));
        return DtoMapper.toReservationResponse(reservation);
    }
    
    @Override
    public void cancelReservation(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", id));
        
        if (reservation.getStatus() == ReservationStatus.CANCELLED) {
            throw new ConflictException("Reservation is already cancelled");
        }
        
        if (reservation.getStatus() == ReservationStatus.COMPLETED) {
            throw new ConflictException("Cannot cancel a completed reservation");
        }
        
        reservation.setStatus(ReservationStatus.CANCELLED);
        reservationRepository.save(reservation);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ReservationResponse> getCustomerReservations(Long customerId) {
        if (!customerRepository.existsById(customerId)) {
            throw new ResourceNotFoundException("Customer", customerId);
        }
        
        List<Reservation> reservations = reservationRepository.findByCustomerId(customerId);
        return DtoMapper.toReservationResponseList(reservations);
    }
    
    private void validateTableBelongsToRestaurant(Table table, Restaurant restaurant) {
        if (!table.getRestaurant().getId().equals(restaurant.getId())) {
            throw new ValidationException(
                    "Table " + table.getId() + " does not belong to restaurant " + restaurant.getId());
        }
    }
    
    private void validateCapacity(Table table, Integer numberOfGuests) {
        if (numberOfGuests > table.getCapacity()) {
            throw new ValidationException(
                    "Number of guests (" + numberOfGuests + 
                    ") exceeds table capacity (" + table.getCapacity() + ")");
        }
    }
    
    private void validateReservationTime(LocalDate date, LocalTime time) {
        LocalDateTime reservationDateTime = LocalDateTime.of(date, time);
        LocalDateTime now = LocalDateTime.now();
        
        if (reservationDateTime.isBefore(now)) {
            throw new ValidationException("Cannot make reservation for past date/time");
        }
    }
    
    private void validateOpeningHours(Restaurant restaurant, LocalTime reservationTime) {
        LocalTime openingTime = restaurant.getOpeningTime();
        LocalTime closingTime = restaurant.getClosingTime();
        
        if (reservationTime.isBefore(openingTime) || reservationTime.isAfter(closingTime) ||
            reservationTime.plusHours(Constants.DEFAULT_TIME_SLOT_DURATION_HOURS)
                    .isAfter(closingTime)) {
            throw new ValidationException(
                    "Reservation time must be within restaurant opening hours (" +
                    openingTime + " - " + closingTime + ")");
        }
    }
    
    private void checkForTimeSlotConflict(Table table, LocalDate date, LocalTime time) {
        LocalTime slotEndTime = time.plusHours(Constants.DEFAULT_TIME_SLOT_DURATION_HOURS);
        
        List<Reservation> activeReservations = reservationRepository
                .findActiveReservationsByTableAndDate(table.getId(), date, ReservationStatus.CANCELLED);
        
        boolean hasConflict = activeReservations.stream()
                .anyMatch(reservation -> {
                    LocalTime resStart = reservation.getReservationTime();
                    LocalTime resEnd = resStart.plusHours(Constants.DEFAULT_TIME_SLOT_DURATION_HOURS);
                    return isTimeSlotOverlapping(resStart, resEnd, time, slotEndTime);
                });
        
        if (hasConflict) {
            throw new ConflictException(
                    "Table " + table.getTableNumber() + 
                    " is already reserved for this time slot");
        }
    }
    
    private boolean isTimeSlotOverlapping(
            LocalTime start1, LocalTime end1, LocalTime start2, LocalTime end2) {
        return start1.isBefore(end2) && start2.isBefore(end1);
    }
}

