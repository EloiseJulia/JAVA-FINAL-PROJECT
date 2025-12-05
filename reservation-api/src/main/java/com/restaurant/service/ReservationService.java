package com.restaurant.service;

import com.restaurant.dto.request.CreateReservationRequest;
import com.restaurant.dto.response.ReservationResponse;
import com.restaurant.exception.*;
import com.restaurant.model.Customer;
import com.restaurant.model.Reservation;
import com.restaurant.model.ReservationStatus;
import com.restaurant.model.RestaurantTable;
import com.restaurant.repository.ReservationRepository;
import com.restaurant.repository.TableRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReservationService {
    
    private final ReservationRepository reservationRepository;
    private final TableRepository tableRepository;
    private final CustomerService customerService;
    private final RestaurantService restaurantService;
    
    public ReservationService(ReservationRepository reservationRepository,
                             TableRepository tableRepository,
                             CustomerService customerService,
                             RestaurantService restaurantService) {
        this.reservationRepository = reservationRepository;
        this.tableRepository = tableRepository;
        this.customerService = customerService;
        this.restaurantService = restaurantService;
    }
    
    @Transactional
    public ReservationResponse createReservation(CreateReservationRequest request) {
        // Basic validation
        validateReservationRequest(request);
        
        // Get customer
        Customer customer = customerService.getCustomerEntity(request.getCustomerId());
        
        // Check availability and get table
        RestaurantTable table = assignTable(request);
        
        // Double-check for conflicts (important safety check)
        validateNoConflict(table.getId(), request.getReservationTime());
        
        // Create reservation
        Reservation reservation = new Reservation(
                request.getReservationTime(),
                request.getNumberOfGuests(),
                customer,
                table
        );
        
        if (request.getSpecialRequests() != null) {
            reservation.setSpecialRequests(request.getSpecialRequests());
        }
        
        reservation.setStatus(ReservationStatus.CONFIRMED);
        reservation.setCreatedAt(LocalDateTime.now());
        
        Reservation savedReservation = reservationRepository.save(reservation);
        
        return convertToResponse(savedReservation);
    }
    
    public ReservationResponse getReservationById(Long id, Long customerId) {
        Reservation reservation = reservationRepository.findByIdAndCustomerId(id, customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found or not accessible"));
        return convertToResponse(reservation);
    }
    
    public List<ReservationResponse> getCustomerReservations(Long customerId) {
        return reservationRepository.findByCustomerId(customerId).stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional
    public ReservationResponse cancelReservation(Long id, Long customerId) {
        Reservation reservation = reservationRepository.findByIdAndCustomerId(id, customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", id));
        
        // Business rule: can only cancel PENDING or CONFIRMED reservations
        if (reservation.getStatus() != ReservationStatus.PENDING && 
            reservation.getStatus() != ReservationStatus.CONFIRMED) {
            throw new ConflictException("Cannot cancel a " + reservation.getStatus() + " reservation");
        }
        
        reservation.setStatus(ReservationStatus.CANCELLED);
        reservation.setUpdatedAt(LocalDateTime.now());
        
        Reservation updatedReservation = reservationRepository.save(reservation);
        
        return convertToResponse(updatedReservation);
    }
    
    @Transactional
    public ReservationResponse updateReservationStatus(Long id, ReservationStatus newStatus) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", id));
        
        // Validate status transition
        validateStatusTransition(reservation.getStatus(), newStatus);
        
        reservation.setStatus(newStatus);
        reservation.setUpdatedAt(LocalDateTime.now());
        
        Reservation updatedReservation = reservationRepository.save(reservation);
        
        return convertToResponse(updatedReservation);
    }
    
    private void validateReservationRequest(CreateReservationRequest request) {
        // Check if reservation time is in the past
        if (request.getReservationTime().isBefore(LocalDateTime.now())) {
            throw new ValidationException("Cannot make reservations in the past");
        }
        
        // Check number of guests
        if (request.getNumberOfGuests() <= 0) {
            throw new ValidationException("Number of guests must be positive");
        }
        
        // Check if reservation is too far in advance (optional)
        if (request.getReservationTime().isAfter(LocalDateTime.now().plusMonths(3))) {
            throw new ValidationException("Cannot make reservations more than 3 months in advance");
        }
    }
    
    private RestaurantTable assignTable(CreateReservationRequest request) {
        // Calculate time slot (2-hour slot)
        LocalDateTime slotStart = request.getReservationTime()
                .withMinute(0)
                .withSecond(0)
                .withNano(0);
        LocalDateTime slotEnd = slotStart.plusHours(2);
        
        // Find available tables
        List<RestaurantTable> availableTables = tableRepository.findAvailableTables(
                request.getRestaurantId(),
                request.getNumberOfGuests(),
                slotStart,
                slotEnd);
        
        if (availableTables.isEmpty()) {
            // 生成更准确的错误消息
            String errorMessage = generateAvailabilityErrorMessage(
                    request.getRestaurantId(),
                    request.getNumberOfGuests(),
                    request.getReservationTime()
            );
            throw new ConflictException(errorMessage);
        }
        
        // Choose the smallest table that fits the party
        return availableTables.stream()
                .min((t1, t2) -> Integer.compare(t1.getCapacity(), t2.getCapacity()))
                .orElseThrow(() -> new ConflictException("No suitable table found"));
    }
    
    private String generateAvailabilityErrorMessage(Long restaurantId, Integer numberOfGuests, LocalDateTime reservationTime) {
        // 获取餐厅所有餐桌
        List<RestaurantTable> allTables = tableRepository.findByRestaurantId(restaurantId);
        
        // 计算最大容量
        int maxCapacity = allTables.stream()
                .mapToInt(RestaurantTable::getCapacity)
                .max()
                .orElse(0);
        
        // 检查是否是容量问题
        if (maxCapacity < numberOfGuests) {
            return String.format(
                "No table can accommodate %d guests. Maximum table capacity is %d.",
                numberOfGuests, maxCapacity
            );
        }
        
        // 否则是时间冲突问题
        String time = reservationTime.toLocalTime().toString();
        return String.format(
            "All tables are booked for %s. Please choose a different time.",
            time
        );
    }
    
    private void validateNoConflict(Long tableId, LocalDateTime reservationTime) {
        // Calculate time slot (2-hour slot)
        LocalDateTime slotStart = reservationTime
                .withMinute(0)
                .withSecond(0)
                .withNano(0);
        LocalDateTime slotEnd = slotStart.plusHours(2);
        
        // Check if there's already a reservation for this table and time
        boolean hasConflict = reservationRepository.existsConflictingReservation(
                tableId,
                slotStart,
                slotEnd
        );
        
        if (hasConflict) {
            throw new ConflictException("This table is already booked for the selected time");
        }
    }
    
    private void validateStatusTransition(ReservationStatus current, ReservationStatus next) {
        // Define valid transitions
        switch (current) {
            case PENDING:
                if (next != ReservationStatus.CONFIRMED && next != ReservationStatus.CANCELLED) {
                    throw new ValidationException("Invalid status transition from PENDING to " + next);
                }
                break;
            case CONFIRMED:
                if (next != ReservationStatus.COMPLETED && next != ReservationStatus.CANCELLED && 
                    next != ReservationStatus.NO_SHOW) {
                    throw new ValidationException("Invalid status transition from CONFIRMED to " + next);
                }
                break;
            case CANCELLED:
            case COMPLETED:
            case NO_SHOW:
                throw new ConflictException("Cannot change status of a " + current + " reservation");
        }
    }
    
    private ReservationResponse convertToResponse(Reservation reservation) {
        return new ReservationResponse(
                reservation.getId(),
                reservation.getReservationTime(),
                reservation.getNumberOfGuests(),
                reservation.getStatus(),
                reservation.getSpecialRequests(),
                reservation.getCustomer().getId(),
                reservation.getCustomer().getFullName(),
                reservation.getTable().getId(),
                reservation.getTable().getTableNumber(),
                reservation.getTable().getRestaurant().getId(),
                reservation.getTable().getRestaurant().getName(),
                reservation.getCreatedAt(),
                reservation.getUpdatedAt()
        );
    }
}